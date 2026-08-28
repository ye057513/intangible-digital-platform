package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ContentAudit;
import com.digital.culture.mapper.ContentAuditMapper;
import com.digital.culture.service.ContentAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ContentAuditServiceImpl implements ContentAuditService {

    @Autowired
    private ContentAuditMapper contentAuditMapper;

    @Override
    public Result<String> addAuditRecord(ContentAudit audit) {
        int rows = contentAuditMapper.insert(audit);
        return rows > 0 ? Result.success("审核记录添加成功") : Result.fail("审核记录添加失败");
    }

    @Override
    public Result<List<ContentAudit>> getAuditsByTarget(String targetType, Long targetId) {
        List<ContentAudit> audits = contentAuditMapper.selectByTarget(targetType, targetId);
        return Result.success(audits);
    }

    @Override
    public Result<List<ContentAudit>> getAllAudits() {
        List<ContentAudit> audits = contentAuditMapper.selectAll();
        return Result.success(audits);
    }
}
