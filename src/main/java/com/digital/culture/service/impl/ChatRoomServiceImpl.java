package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ChatRoom;
import com.digital.culture.entity.ChatRoomMember;
import com.digital.culture.mapper.ChatMessageMapper;
import com.digital.culture.mapper.ChatRoomMapper;
import com.digital.culture.mapper.ChatRoomMemberMapper;
import com.digital.culture.mapper.UserMapper;
import com.digital.culture.entity.User;
import com.digital.culture.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
public class ChatRoomServiceImpl implements ChatRoomService {

    @Autowired
    private ChatRoomMapper chatRoomMapper;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private ChatRoomMemberMapper roomMemberMapper;

    @Autowired
    private UserMapper userMapper;

    private final Random random = new Random();

    private String generateUniqueRoomCode() {
        String roomCode;
        do {
            int code = 100000 + random.nextInt(900000);
            roomCode = String.valueOf(code);
        } while (chatRoomMapper.selectByRoomCode(roomCode) != null);
        return roomCode;
    }

    @Override
    @Transactional
    public Result<String> addChatRoom(ChatRoom chatRoom) {
        if (chatRoom.getName() == null || chatRoom.getName().trim().isEmpty()) {
            return Result.fail("房间名称不能为空");
        }
        if (chatRoom.getStatus() == null) {
            chatRoom.setStatus(1);
        }
        if (chatRoom.getRoomCode() == null || chatRoom.getRoomCode().trim().isEmpty()) {
            chatRoom.setRoomCode(generateUniqueRoomCode());
        } else {
            if (chatRoomMapper.selectByRoomCode(chatRoom.getRoomCode()) != null) {
                return Result.fail("房间ID已存在，请使用新的ID");
            }
        }
        chatRoomMapper.insert(chatRoom);

        if (chatRoom.getOwnerId() != null) {
            ChatRoomMember member = new ChatRoomMember();
            member.setRoomId(chatRoom.getId());
            member.setUserId(chatRoom.getOwnerId());
            member.setRole(2);
            roomMemberMapper.insert(member);
        }

        return Result.success("创建聊天室成功，房间ID：" + chatRoom.getRoomCode());
    }

    @Override
    public Result<String> updateChatRoom(ChatRoom chatRoom) {
        if (chatRoom.getId() == null) {
            return Result.fail("房间ID不能为空");
        }
        ChatRoom existing = chatRoomMapper.selectById(chatRoom.getId());
        if (existing == null) {
            return Result.fail("聊天室不存在");
        }
        if (chatRoom.getRoomCode() != null && !chatRoom.getRoomCode().equals(existing.getRoomCode())) {
            ChatRoom byCode = chatRoomMapper.selectByRoomCode(chatRoom.getRoomCode());
            if (byCode != null && !byCode.getId().equals(chatRoom.getId())) {
                return Result.fail("房间ID已存在，请使用新的ID");
            }
        }
        chatRoomMapper.update(chatRoom);
        return Result.success("更新聊天室成功");
    }

    @Override
    @Transactional
    public Result<String> deleteChatRoom(Long id, Long userId, Integer userRole) {
        if (id == null) {
            return Result.fail("房间ID不能为空");
        }
        ChatRoom existing = chatRoomMapper.selectById(id);
        if (existing == null) {
            return Result.fail("聊天室不存在");
        }

        if (userRole != 3 && (existing.getOwnerId() == null || !existing.getOwnerId().equals(userId))) {
            return Result.fail("无权解散该聊天室");
        }

        chatMessageMapper.deleteByRoomId(id);
        roomMemberMapper.deleteByRoomId(id);
        chatRoomMapper.deleteById(id);
        return Result.success("删除聊天室成功");
    }

    @Override
    public Result<ChatRoom> getChatRoomById(Long id) {
        if (id == null) {
            return Result.fail("房间ID不能为空");
        }
        ChatRoom chatRoom = chatRoomMapper.selectById(id);
        if (chatRoom == null) {
            return Result.fail("聊天室不存在");
        }
        return Result.success(chatRoom);
    }

    @Override
    public Result<ChatRoom> getChatRoomByCode(String roomCode) {
        if (roomCode == null || roomCode.trim().isEmpty()) {
            return Result.fail("房间ID不能为空");
        }
        ChatRoom chatRoom = chatRoomMapper.selectByRoomCode(roomCode);
        if (chatRoom == null) {
            return Result.fail("聊天室不存在");
        }
        return Result.success(chatRoom);
    }

    @Override
    public Result<List<ChatRoom>> getActiveChatRooms() {
        List<ChatRoom> rooms = chatRoomMapper.selectAllActive();
        return Result.success(rooms);
    }

    @Override
    public Result<List<ChatRoom>> getAllChatRooms() {
        List<ChatRoom> rooms = chatRoomMapper.selectAll();
        return Result.success(rooms);
    }

    @Override
    public Result<List<ChatRoom>> getRoomsByOwnerId(Long ownerId) {
        if (ownerId == null) {
            return Result.fail("用户ID不能为空");
        }
        List<ChatRoom> rooms = chatRoomMapper.selectByOwnerId(ownerId);
        return Result.success(rooms);
    }

    @Override
    public Result<String> setRoomAdmin(Long roomId, Long targetUserId, boolean isAdmin, Long operatorId) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null)
            return Result.fail("聊天室不存在");

        if (room.getOwnerId() == null || !room.getOwnerId().equals(operatorId)) {
            return Result.fail("只有群主可以授权管理员");
        }

        ChatRoomMember member = roomMemberMapper.selectByRoomAndUser(roomId, targetUserId);
        if (member == null) {
            member = new ChatRoomMember();
            member.setRoomId(roomId);
            member.setUserId(targetUserId);
            member.setRole(isAdmin ? 1 : 0);
            roomMemberMapper.insert(member);
        } else {
            if (member.getRole() == 2)
                return Result.fail("不能修改群主权限");
            member.setRole(isAdmin ? 1 : 0);
            roomMemberMapper.updateById(member);
        }

        return Result.success(isAdmin ? "已授权管理员" : "已撤销管理员权限");
    }

    @Override
    public Result<String> joinRoom(Long roomId, Long userId) {
        ChatRoomMember existing = roomMemberMapper.selectByRoomAndUser(roomId, userId);
        if (existing != null)
            return Result.success("已在房间中");

        ChatRoomMember member = new ChatRoomMember();
        member.setRoomId(roomId);
        member.setUserId(userId);
        member.setRole(0);
        roomMemberMapper.insert(member);
        return Result.success("加入房间成功");
    }

    @Override
    public Result<List<ChatRoomMember>> getRoomMembers(Long roomId) {
        List<ChatRoomMember> members = roomMemberMapper.selectByRoomId(roomId);
        return Result.success(members);
    }

    @Override
    public Result<List<ChatRoomMember>> getRoomMembersWithUserInfo(Long roomId) {
        List<ChatRoomMember> members = roomMemberMapper.selectByRoomIdWithUserInfo(roomId);

        for (ChatRoomMember member : members) {
            User user = userMapper.selectById(member.getUserId());
            if (user != null) {
                member.setUsername(user.getUsername());
                member.setUserRole(user.getRole());
            }
        }

        return Result.success(members);
    }

    @Override
    @Transactional
    public Result<String> inviteMember(Long roomId, Long targetUserId, Long operatorId, Integer operatorRole) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            return Result.fail("聊天室不存在");
        }

        boolean isOwner = room.getOwnerId() != null && room.getOwnerId().equals(operatorId);
        boolean isSystemAdmin = operatorRole != null && operatorRole == 3;

        if (!isOwner && !isSystemAdmin) {
            return Result.fail("只有群主和管理员可以邀请成员");
        }

        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            return Result.fail("目标用户不存在");
        }

        ChatRoomMember existing = roomMemberMapper.selectByRoomAndUser(roomId, targetUserId);
        if (existing != null) {
            return Result.fail("该用户已在房间中");
        }

        ChatRoomMember member = new ChatRoomMember();
        member.setRoomId(roomId);
        member.setUserId(targetUserId);
        member.setUsername(targetUser.getUsername());
        member.setRole(0);
        roomMemberMapper.insert(member);

        return Result.success("成功邀请 " + targetUser.getUsername() + " 加入房间");
    }

    @Override
    @Transactional
    public Result<String> removeMember(Long roomId, Long memberId, Long operatorId, Integer operatorRole) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            return Result.fail("聊天室不存在");
        }

        boolean isOwner = room.getOwnerId() != null && room.getOwnerId().equals(operatorId);
        boolean isSystemAdmin = operatorRole != null && operatorRole == 3;

        if (!isOwner && !isSystemAdmin) {
            return Result.fail("只有群主和管理员可以移除成员");
        }

        ChatRoomMember member = roomMemberMapper.selectById(memberId);
        if (member == null || !member.getRoomId().equals(roomId)) {
            return Result.fail("成员不存在或不属于此房间");
        }

        if (member.getRole() != null && member.getRole() == 2) {
            return Result.fail("不能移除群主");
        }

        if (member.getUserId().equals(operatorId)) {
            return Result.fail("不能移除自己（如需离开请使用退出功能）");
        }

        roomMemberMapper.deleteById(memberId);

        User removedUser = userMapper.selectById(member.getUserId());
        String userName = removedUser != null ? removedUser.getUsername() : "该用户";

        return Result.success("已将 " + userName + " 移出房间");
    }
}