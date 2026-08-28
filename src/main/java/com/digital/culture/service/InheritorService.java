package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Inheritor;
import com.digital.culture.entity.IntangibleCulture;
import java.util.List;

public interface InheritorService {
    Result<String> addInheritor(Inheritor inheritor); // 新增传承人

    Result<String> applyToInheritor(Inheritor inheritor, Long userId); // 申请成为传承人

    Result<List<Inheritor>> getInheritorByCultureId(Long cultureId); // 按非遗ID查传承人

    Result<String> deleteInheritor(Long id); // 删除传承人

    Result<Inheritor> getInheritorById(Long id); // 按ID查传承人

    Result<Inheritor> getProfileByUserId(Long userId); // 通过用户ID获取传承人资料

    Result<String> updateProfile(Inheritor inheritor); // 更新传承人资料

    Result<String> updateCultureInfo(IntangibleCulture culture, Long userId); // 更新关联非遗资料

    Result<String> addCultureInfo(IntangibleCulture culture, Long userId); // 添加非遗资料

    Result<List<Inheritor>> getAllInheritors(); // 获取所有传承人

    Result<String> auditInheritor(Long id, Integer status); // 审核传承人资质

    Result<String> updateInheritorStatus(Long id, Integer status); // 更新传承人状态

    Result<List<Inheritor>> getApprovedInheritors(); // 获取已通过的传承人列表

    Result<String> updateAvatar(Long id, String avatarUrl); // 更新传承人头像

    Result<String> updateInheritor(Inheritor inheritor); // 更新传承人资料
}