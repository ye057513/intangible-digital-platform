package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ChatMessage;
import java.util.List;

public interface ChatMessageService {
    Result<String> saveMessage(ChatMessage message);

    Result<List<ChatMessage>> getMessagesByRoomId(Long roomId);

    Result<List<ChatMessage>> getRecentMessages(Long roomId, int limit);
}
