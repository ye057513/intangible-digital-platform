package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.LearningRecord;
import java.util.List;

public interface LearningRecordService {
    Result<String> addRecord(LearningRecord record);

    Result<String> saveOrUpdateRecord(LearningRecord record); // 保存或更新进度

    Result<List<LearningRecord>> getRecordsByUserId(Long userId);
}
