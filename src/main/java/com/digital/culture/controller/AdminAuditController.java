package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ContentAudit;
import com.digital.culture.service.ContentAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/audit")
public class AdminAuditController {

    @Autowired
    private ContentAuditService contentAuditService;

    @GetMapping("/list")
    public Result<List<ContentAudit>> getAllAudits() {
        return contentAuditService.getAllAudits();
    }

    @GetMapping("/target/{targetType}/{targetId}")
    public Result<List<ContentAudit>> getAuditsByTarget(@PathVariable String targetType, @PathVariable Long targetId) {
        return contentAuditService.getAuditsByTarget(targetType, targetId);
    }

    @PostMapping("/add")
    public Result<String> addAuditRecord(@RequestBody ContentAudit audit) {
        return contentAuditService.addAuditRecord(audit);
    }
}
