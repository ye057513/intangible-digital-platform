package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.LearningRecord;
import com.digital.culture.service.LearningRecordService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/learning")
public class LearningRecordController {

    @Autowired
    private LearningRecordService learningRecordService;

    // 获取我的学习记录
    @GetMapping("/records")
    public Result<List<LearningRecord>> getMyRecords(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.fail("未登录");
        return learningRecordService.getRecordsByUserId(userId);
    }

    // 保存/更新学习进度
    @PostMapping("/record/sync")
    public Result<String> syncRecord(@RequestBody LearningRecord record, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.fail("未登录");
        record.setUserId(userId);
        return learningRecordService.saveOrUpdateRecord(record);
    }
}
