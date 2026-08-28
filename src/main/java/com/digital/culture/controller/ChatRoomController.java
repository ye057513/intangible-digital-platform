package com.digital.culture.controller;

import com.digital.culture.common.config.ChatWebSocketHandler;
import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ChatMessage;
import com.digital.culture.entity.ChatRoom;
import com.digital.culture.entity.ChatRoomMember;
import com.digital.culture.entity.User;
import com.digital.culture.mapper.ChatRoomMapper;
import com.digital.culture.mapper.UserMapper;
import com.digital.culture.service.ChatMessageService;
import com.digital.culture.service.ChatRoomService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatRoomController {

    @Autowired
    private ChatRoomService chatRoomService;

    @Autowired
    private ChatMessageService messageService;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ChatRoomMapper chatRoomMapper;

    // 获取当前活跃的交流室列表
    @GetMapping("/rooms")
    public Result<List<ChatRoom>> getActiveRooms() {
        return chatRoomService.getActiveChatRooms();
    }

    // 根据房间ID获取历史消息（包含发送者角色信息）
    @GetMapping("/room/{roomId}/messages")
    public Result<List<ChatMessage>> getMessages(@PathVariable Long roomId) {
        return messageService.getMessagesByRoomId(roomId);
    }

    // 获取特定房间详情
    @GetMapping("/room/{roomId}")
    public Result<ChatRoom> getRoomInfo(@PathVariable Long roomId) {
        return chatRoomService.getChatRoomById(roomId);
    }

    // 根据房间ID号查找房间
    @GetMapping("/room/code/{roomCode}")
    public Result<ChatRoom> getRoomByCode(@PathVariable String roomCode) {
        return chatRoomService.getChatRoomByCode(roomCode);
    }

    // 获取当前用户创建的房间列表
    @GetMapping("/rooms/my")
    public Result<List<ChatRoom>> getMyRooms(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return chatRoomService.getRoomsByOwnerId(userId);
    }

    // 更新交流室信息（仅限群主和管理员）
    @PutMapping("/room/{roomId}")
    public Result<String> updateRoom(@PathVariable Long roomId, @RequestBody ChatRoom chatRoom,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        ChatRoom existing = chatRoomService.getChatRoomById(roomId).getData();
        if (existing == null) {
            return Result.fail("聊天室不存在");
        }

        boolean isOwner = existing.getOwnerId() != null && existing.getOwnerId().equals(userId);
        boolean isSystemAdmin = role != null && role == 3;

        if (!isOwner && !isSystemAdmin) {
            return Result.fail("只有群主和管理员可以修改房间信息");
        }

        chatRoom.setId(roomId);
        chatRoom.setOwnerId(existing.getOwnerId());
        return chatRoomService.updateChatRoom(chatRoom);
    }

    // 发送消息（自动记录发送者角色）
    @PostMapping("/message/send")
    public Result<String> sendMessage(@RequestBody ChatMessage message, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        Integer role = (Integer) request.getAttribute("role");

        message.setSenderId(userId);

        if (username == null || username.trim().isEmpty()) {
            try {
                User user = userMapper.selectById(userId);
                username = user != null ? user.getUsername() : "用户" + userId;
            } catch (Exception e) {
                username = "用户" + userId;
            }
        }
        message.setSenderName(username);

        if (role == null) {
            role = 1;
        }
        message.setSenderRole(role);

        Result<String> result = messageService.saveMessage(message);

        if (result.getCode() == 1) {
            chatWebSocketHandler.broadcastToRoom(message.getRoomId(), message);
        }

        return result;
    }

    // 创建交流室（仅限传承人和管理员）
    @PostMapping("/room/create")
    public Result<String> createRoom(@RequestBody ChatRoom chatRoom, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        if (role != 2 && role != 3) {
            return Result.fail("只有传承人和管理员可以创建交流室");
        }

        chatRoom.setOwnerId(userId);
        return chatRoomService.addChatRoom(chatRoom);
    }

    // 解散交流室（仅限群主和系统管理员）
    @DeleteMapping("/room/{roomId}")
    public Result<String> dissolveRoom(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        return chatRoomService.deleteChatRoom(roomId, userId, role);
    }

    // 授权/撤销房间管理员（仅限群主）
    @PostMapping("/room/{roomId}/admin")
    public Result<String> setRoomAdmin(@PathVariable Long roomId, @RequestParam Long targetUserId,
            @RequestParam boolean isAdmin, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        return chatRoomService.setRoomAdmin(roomId, targetUserId, isAdmin, operatorId);
    }

    // 加入交流室
    @PostMapping("/room/{roomId}/join")
    public Result<String> joinRoom(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return chatRoomService.joinRoom(roomId, userId);
    }

    // 邀请成员加入房间（群主和管理员可操作）
    @PostMapping("/room/{roomId}/invite")
    public Result<String> inviteMember(@PathVariable Long roomId, @RequestParam Long targetUserId,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        Integer operatorRole = (Integer) request.getAttribute("role");
        return chatRoomService.inviteMember(roomId, targetUserId, operatorId, operatorRole);
    }

    // 踢出成员（群主和管理员可操作）
    @DeleteMapping("/room/{roomId}/member/{memberId}")
    public Result<String> removeMember(@PathVariable Long roomId, @PathVariable Long memberId,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("userId");
        Integer operatorRole = (Integer) request.getAttribute("role");
        return chatRoomService.removeMember(roomId, memberId, operatorId, operatorRole);
    }

    // 获取交流室成员（包含系统角色信息）
    @GetMapping("/room/{roomId}/members")
    public Result<List<ChatRoomMember>> getRoomMembers(@PathVariable Long roomId) {
        return chatRoomService.getRoomMembersWithUserInfo(roomId);
    }

    // ==================== 视频会议状态管理 ====================

    // 获取房间会议状态
    @GetMapping("/room/{roomId}/meeting/status")
    public Result<Map<String, Object>> getMeetingStatus(@PathVariable Long roomId) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            return Result.fail("房间不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("meetingStatus", room.getMeetingStatus() != null ? room.getMeetingStatus() : 0);
        data.put("meetingHostId", room.getMeetingHostId());
        data.put("meetingStartTime", room.getMeetingStartTime());
        return Result.success(data);
    }

    // 开始视频会议（仅限管理员和传承人）
    @PostMapping("/room/{roomId}/meeting/start")
    public Result<String> startMeeting(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        if (role != 2 && role != 3) {
            return Result.fail("只有管理员和传承人可以发起视频会议");
        }

        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            return Result.fail("房间不存在");
        }

        if (room.getMeetingStatus() != null && room.getMeetingStatus() == 1) {
            return Result.fail("该房间已有视频会议在进行中");
        }

        room.setMeetingStatus(1);
        room.setMeetingHostId(userId);
        room.setMeetingStartTime(new Date());
        chatRoomMapper.updateMeetingStatus(room);

        return Result.success("视频会议已开启");
    }

    // 结束视频会议
    @PostMapping("/room/{roomId}/meeting/end")
    public Result<String> endMeeting(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            return Result.fail("房间不存在");
        }

        // 只有会议发起人和管理员可以结束会议
        boolean isHost = room.getMeetingHostId() != null && room.getMeetingHostId().equals(userId);
        boolean isAdmin = role != null && role == 3;

        if (!isHost && !isAdmin) {
            return Result.fail("只有会议发起人和管理员可以结束会议");
        }

        room.setMeetingStatus(0);
        room.setMeetingHostId(null);
        room.setMeetingStartTime(null);
        chatRoomMapper.updateMeetingStatus(room);

        return Result.success("视频会议已结束");
    }
}