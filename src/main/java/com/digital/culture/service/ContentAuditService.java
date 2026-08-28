package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.ContentAudit;
import java.util.List;

public interface ContentAuditService {
    Result<String> addAuditRecord(ContentAudit audit);

    Result<List<ContentAudit>> getAuditsByTarget(String targetType, Long targetId);

    Result<List<ContentAudit>> getAllAudits();
}
