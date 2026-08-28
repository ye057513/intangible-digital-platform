package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.LearningRecord;
import com.digital.culture.mapper.LearningRecordMapper;
import com.digital.culture.service.LearningRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LearningRecordServiceImpl implements LearningRecordService {

    @Autowired
    private LearningRecordMapper learningRecordMapper;

    @Override
    public Result<String> addRecord(LearningRecord record) {
        learningRecordMapper.insert(record);
        return Result.success("学习记录已保存");
    }

    @Override
    public Result<String> saveOrUpdateRecord(LearningRecord record) {
        if (record.getUserId() == null || record.getCultureId() == null) {
            return Result.fail("参数不全");
        }
        
        // 查找是否已有记录
        LearningRecord existing = learningRecordMapper.selectByUserAndCulture(record.getUserId(), record.getCultureId());
        if (existing == null) {
            learningRecordMapper.insert(record);
        } else {
            // 更新进度
            existing.setProgress(record.getProgress());
            existing.setLastViewTime(new java.util.Date());
            learningRecordMapper.updateById(existing);
        }
        return Result.success("学习进度已同步");
    }

    @Override
    public Result<List<LearningRecord>> getRecordsByUserId(Long userId) {
        List<LearningRecord> records = learningRecordMapper.selectByUserId(userId);
        return Result.success(records);
    }
}
