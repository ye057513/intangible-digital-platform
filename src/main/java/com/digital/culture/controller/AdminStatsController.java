package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IntangibleCultureMapper cultureMapper;

    @Autowired
    private InheritorMapper inheritorMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private LearningRecordMapper learningRecordMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userMapper.selectAll().size());
        stats.put("totalCultures", cultureMapper.selectAll().size());
        stats.put("totalInheritors", inheritorMapper.selectAll().size());
        stats.put("totalVideos", videoMapper.selectAll().size());
        stats.put("totalMaterials", materialMapper.selectAll().size());
        
        // 热门非遗排行
        stats.put("hotCultures", cultureMapper.selectHotCulture().subList(0, Math.min(5, cultureMapper.selectHotCulture().size())));
        
        // 总学习次数
        stats.put("totalLearningCount", learningRecordMapper.selectCount(null));
        
        return Result.success(stats);
    }
}
