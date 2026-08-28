package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ChatRoom;
import com.digital.culture.service.ChatRoomService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/chat")
public class AdminChatRoomController {

    @Autowired
    private ChatRoomService chatRoomService;

    // 获取所有交流室（含历史/关闭的）
    @GetMapping("/rooms")
    public Result<List<ChatRoom>> getAllRooms() {
        return chatRoomService.getAllChatRooms();
    }

    // 新增交流室
    @PostMapping("/room/add")
    public Result<String> addRoom(@RequestBody ChatRoom chatRoom, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        chatRoom.setOwnerId(userId);
        return chatRoomService.addChatRoom(chatRoom);
    }

    // 修改交流室信息（如名称、状态）
    @PutMapping("/room/update")
    public Result<String> updateRoom(@RequestBody ChatRoom chatRoom) {
        return chatRoomService.updateChatRoom(chatRoom);
    }

    // 删除交流室
    @DeleteMapping("/room/delete/{id}")
    public Result<String> deleteRoom(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        return chatRoomService.deleteChatRoom(id, userId, role);
    }
}
