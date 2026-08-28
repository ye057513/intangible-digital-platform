package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ChatMessage;
import com.digital.culture.mapper.ChatMessageMapper;
import com.digital.culture.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ChatMessageServiceImpl implements ChatMessageService {

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Override
    public Result<String> saveMessage(ChatMessage message) {
        if (message.getRoomId() == null) {
            return Result.fail("房间ID不能为空");
        }
        if (message.getContent() == null || message.getContent().trim().isEmpty()) {
            return Result.fail("消息内容不能为空");
        }
        chatMessageMapper.insert(message);
        return Result.success("消息发送成功");
    }

    @Override
    public Result<List<ChatMessage>> getMessagesByRoomId(Long roomId) {
        if (roomId == null) {
            return Result.fail("房间ID不能为空");
        }
        List<ChatMessage> messages = chatMessageMapper.selectByRoomId(roomId);
        return Result.success(messages);
    }

    @Override
    public Result<List<ChatMessage>> getRecentMessages(Long roomId, int limit) {
        if (roomId == null) {
            return Result.fail("房间ID不能为空");
        }
        if (limit <= 0) {
            limit = 50; // 默认返回50条
        }
        List<ChatMessage> messages = chatMessageMapper.selectRecentByRoomId(roomId, limit);
        // 反转列表，让消息按时间正序排列
        Collections.reverse(messages);
        return Result.success(messages);
    }
}
