package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ChatRoom;
import com.digital.culture.entity.ChatRoomMember;
import java.util.List;

public interface ChatRoomService {
    Result<String> addChatRoom(ChatRoom chatRoom);

    Result<String> updateChatRoom(ChatRoom chatRoom);

    Result<String> deleteChatRoom(Long id, Long userId, Integer userRole);

    Result<ChatRoom> getChatRoomById(Long id);

    Result<ChatRoom> getChatRoomByCode(String roomCode);

    Result<List<ChatRoom>> getActiveChatRooms();

    Result<List<ChatRoom>> getAllChatRooms();

    Result<List<ChatRoom>> getRoomsByOwnerId(Long ownerId);

    Result<String> setRoomAdmin(Long roomId, Long targetUserId, boolean isAdmin, Long operatorId);

    Result<String> joinRoom(Long roomId, Long userId);

    Result<List<ChatRoomMember>> getRoomMembers(Long roomId);

    Result<List<ChatRoomMember>> getRoomMembersWithUserInfo(Long roomId);

    Result<String> inviteMember(Long roomId, Long targetUserId, Long operatorId, Integer operatorRole);

    Result<String> removeMember(Long roomId, Long memberId, Long operatorId, Integer operatorRole);
}