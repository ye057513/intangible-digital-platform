package com.digital.culture.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 视频会议WebSocket信令服务器
 * 用于交换WebRTC的SDP和ICE候选
 */
@Component
public class MeetingWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 房间 -> 会话列表
    private static final Map<String, CopyOnWriteArrayList<WebSocketSession>> rooms = new ConcurrentHashMap<>();

    // 会话 -> 用户信息
    private static final Map<String, UserInfo> sessionUsers = new ConcurrentHashMap<>();

    static class UserInfo {
        Long userId;
        String username;
        String roomId;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = (Long) session.getAttributes().get("userId");
        String username = (String) session.getAttributes().get("username");

        // 从URL参数获取roomId
        String query = session.getUri().getQuery();
        String roomId = "default";
        if (query != null && query.contains("roomId=")) {
            try {
                String[] parts = query.split("roomId=");
                if (parts.length > 1) {
                    roomId = parts[1].split("&")[0];
                }
            } catch (Exception e) {
                System.err.println("Failed to parse roomId: " + e.getMessage());
            }
        }

        UserInfo info = new UserInfo();
        info.userId = userId;
        info.username = username != null ? username : "用户" + userId;
        info.roomId = roomId;
        sessionUsers.put(session.getId(), info);

        rooms.computeIfAbsent(roomId, k -> new CopyOnWriteArrayList<>()).add(session);

        System.out.println("[视频会议] 用户加入: " + info.username + " -> 房间 " + roomId);

        // 通知房间内其他用户有新成员加入
        broadcastToRoom(roomId, session, createMessage("user-joined", Map.of(
            "userId", userId,
            "username", info.username,
            "sessionId", session.getId()
        )));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        UserInfo info = sessionUsers.get(session.getId());
        if (info == null) return;

        try {
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            String type = (String) data.get("type");

            if ("offer".equals(type)) {
                // 转发offer给目标用户
                String targetSessionId = (String) data.get("targetSessionId");
                if (targetSessionId != null) {
                    forwardToSession(targetSessionId, payload);
                } else {
                    // 广播给房间内其他所有人
                    broadcastToRoom(info.roomId, session, payload);
                }
            } else if ("answer".equals(type)) {
                // 转发answer给目标用户
                String targetSessionId = (String) data.get("targetSessionId");
                if (targetSessionId != null) {
                    forwardToSession(targetSessionId, payload);
                }
            } else if ("ice-candidate".equals(type)) {
                // 转发ICE候选给目标用户
                String targetSessionId = (String) data.get("targetSessionId");
                if (targetSessionId != null) {
                    forwardToSession(targetSessionId, payload);
                }
            } else if ("join-room".equals(type)) {
                // 用户请求加入房间，发送房间内现有成员列表
                sendRoomMembers(session, info.roomId);
            }
        } catch (Exception e) {
            System.err.println("[视频会议] 处理消息失败: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        UserInfo info = sessionUsers.remove(session.getId());
        if (info != null) {
            CopyOnWriteArrayList<WebSocketSession> roomSessions = rooms.get(info.roomId);
            if (roomSessions != null) {
                roomSessions.remove(session);
                if (roomSessions.isEmpty()) {
                    rooms.remove(info.roomId);
                }
            }

            // 通知房间内其他用户有成员离开
            broadcastToRoom(info.roomId, session, createMessage("user-left", Map.of(
                "userId", info.userId,
                "username", info.username,
                "sessionId", session.getId()
            )));

            System.out.println("[视频会议] 用户离开: " + info.username + " <- 房间 " + info.roomId);
        }
    }

    private void broadcastToRoom(String roomId, WebSocketSession excludeSession, String payload) {
        CopyOnWriteArrayList<WebSocketSession> roomSessions = rooms.get(roomId);
        if (roomSessions == null) return;

        for (WebSocketSession s : roomSessions) {
            if (s != excludeSession && s.isOpen()) {
                try {
                    s.sendMessage(new TextMessage(payload));
                } catch (Exception e) {
                    System.err.println("[视频会议] 发送消息失败: " + e.getMessage());
                }
            }
        }
    }

    private void forwardToSession(String sessionId, String payload) {
        // 在所有房间中查找目标会话
        for (CopyOnWriteArrayList<WebSocketSession> roomSessions : rooms.values()) {
            for (WebSocketSession s : roomSessions) {
                if (s.getId().equals(sessionId) && s.isOpen()) {
                    try {
                        s.sendMessage(new TextMessage(payload));
                        return;
                    } catch (Exception e) {
                        System.err.println("[视频会议] 转发消息失败: " + e.getMessage());
                    }
                }
            }
        }
    }

    private void sendRoomMembers(WebSocketSession session, String roomId) {
        CopyOnWriteArrayList<WebSocketSession> roomSessions = rooms.get(roomId);
        if (roomSessions == null) return;

        for (WebSocketSession s : roomSessions) {
            if (s != session && s.isOpen()) {
                UserInfo memberInfo = sessionUsers.get(s.getId());
                if (memberInfo != null) {
                    try {
                        session.sendMessage(new TextMessage(createMessage("existing-member", Map.of(
                            "userId", memberInfo.userId,
                            "username", memberInfo.username,
                            "sessionId", s.getId()
                        ))));
                    } catch (Exception e) {
                        System.err.println("[视频会议] 发送成员列表失败: " + e.getMessage());
                    }
                }
            }
        }
    }

    private String createMessage(String type, Map<String, Object> data) {
        try {
            Map<String, Object> message = new java.util.HashMap<>();
            message.put("type", type);
            message.putAll(data);
            return objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            return "{}";
        }
    }
}
