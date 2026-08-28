package com.digital.culture.common.config;

import com.digital.culture.entity.ChatMessage;
import com.digital.culture.service.ChatMessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private ChatMessageService messageService;

    @Autowired
    private ObjectMapper objectMapper;

    // 存储所有在线会话：Key 为 userId，Value 为 session
    private static final Map<Long, WebSocketSession> sessions = new ConcurrentHashMap<>();

    // 存储用户当前所在的房间：Key 为 userId，Value 为 roomId
    private static final Map<Long, Long> userRooms = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            sessions.put(userId, session);

            // 从握手参数中获取 roomId
            String query = session.getUri().getQuery();
            if (query != null && query.contains("roomId=")) {
                try {
                    String[] parts = query.split("roomId=");
                    if (parts.length > 1) {
                        String roomIdStr = parts[1].split("&")[0];
                        Long roomId = Long.parseLong(roomIdStr);
                        userRooms.put(userId, roomId);
                        System.out.println("User " + userId + " connected to room " + roomId);
                    }
                } catch (Exception e) {
                    System.err.println("Failed to parse roomId for user " + userId + ": " + e.getMessage());
                }
            }
        }
    }

    /**
     * 将消息广播给指定房间内的所有在线用户
     */
    public void broadcastToRoom(Long roomId, ChatMessage message) {
        if (roomId == null) {
            System.err.println("Cannot broadcast: roomId is null");
            return;
        }

        try {
            String payload = objectMapper.writeValueAsString(message);
            TextMessage textMessage = new TextMessage(payload);

            int count = 0;
            for (Map.Entry<Long, WebSocketSession> entry : sessions.entrySet()) {
                Long userId = entry.getKey();
                WebSocketSession session = entry.getValue();
                Long userRoomId = userRooms.get(userId);

                // 为了保证万无一失，如果 userRoomId 为空，也可以考虑通过 session 属性再次确认
                if (userRoomId == null) {
                    Object attrRoomId = session.getAttributes().get("roomId");
                    if (attrRoomId instanceof Long)
                        userRoomId = (Long) attrRoomId;
                }

                if (roomId.equals(userRoomId) && session.isOpen()) {
                    try {
                        session.sendMessage(textMessage);
                        count++;
                    } catch (Exception e) {
                        sessions.remove(userId);
                        userRooms.remove(userId);
                    }
                }
            }
            System.out.println("Broadcasted message in room " + roomId + " to " + count + " users");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 如果前端通过 WebSocket 发送消息，也可以在这里处理
        String payload = message.getPayload();
        ChatMessage chatMessage = objectMapper.readValue(payload, ChatMessage.class);

        // 1. 保存消息
        messageService.saveMessage(chatMessage);

        // 2. 广播给房间内的所有人
        broadcastToRoom(chatMessage.getRoomId(), chatMessage);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            sessions.remove(userId);
            userRooms.remove(userId);
        }
    }
}
