package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Inheritor;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.mapper.InheritorMapper;
import com.digital.culture.mapper.IntangibleCultureMapper;
import com.digital.culture.mapper.UserMapper;
import com.digital.culture.service.InheritorService;
import com.digital.culture.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InheritorServiceImpl implements InheritorService {

    @Autowired
    private InheritorMapper inheritorMapper;

    @Autowired
    private IntangibleCultureMapper intangibleCultureMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Result<String> addInheritor(Inheritor inheritor) {
        int rows = inheritorMapper.insert(inheritor);
        return rows > 0 ? Result.success("新增传承人成功") : Result.fail("新增失败");
    }

    @Override
    public Result<String> applyToInheritor(Inheritor inheritor, Long userId) {
        // 1. 检查是否已经申请过
        Inheritor existing = inheritorMapper.selectByUserId(userId);
        if (existing != null) {
            if (existing.getStatus() == 0)
                return Result.fail("申请已提交，请等待审核");
            if (existing.getStatus() == 1)
                return Result.fail("您已经是认证传承人");
        }

        // 2. 设置申请信息
        inheritor.setUserId(userId);
        inheritor.setStatus(0); // 待审核
        int rows = inheritorMapper.insert(inheritor);
        return rows > 0 ? Result.success("入驻申请提交成功，请等待管理员审核") : Result.fail("申请提交失败");
    }

    @Override
    public Result<List<Inheritor>> getInheritorByCultureId(Long cultureId) {
        List<Inheritor> list = inheritorMapper.selectByCultureId(cultureId);
        return Result.success(list);
    }

    @Override
    public Result<String> deleteInheritor(Long id) {
        int rows = inheritorMapper.deleteById(id);
        return rows > 0 ? Result.success("删除传承人成功") : Result.fail("删除失败");
    }

    @Override
    public Result<Inheritor> getInheritorById(Long id) {
        Inheritor inheritor = inheritorMapper.selectById(id);
        if (inheritor == null) {
            return Result.fail("传承人不存在");
        }
        return Result.success(inheritor);
    }

    @Override
    public Result<Inheritor> getProfileByUserId(Long userId) {
        Inheritor inheritor = inheritorMapper.selectByUserId(userId);
        if (inheritor == null) {
            return Result.fail("传承人资料不存在");
        }
        return Result.success(inheritor);
    }

    @Override
    public Result<String> updateProfile(Inheritor inheritor) {
        // 先根据userId查询出传承人信息，获取id
        Inheritor existing = inheritorMapper.selectByUserId(inheritor.getUserId());
        if (existing == null) {
            return Result.fail("传承人不存在");
        }
        // 设置id
        inheritor.setId(existing.getId());
        int rows = inheritorMapper.updateInheritor(inheritor);
        return rows > 0 ? Result.success("更新资料成功") : Result.fail("更新失败");
    }

    @Override
    public Result<String> updateCultureInfo(IntangibleCulture culture, Long userId) {
        // 先通过 userId 查到传承人
        Inheritor inheritor = inheritorMapper.selectByUserId(userId);
        if (inheritor == null) {
            return Result.fail("传承人不存在");
        }
        // 验证传承人的 cultureId 与要更新的 culture.id 匹配
        if (!inheritor.getCultureId().equals(culture.getId())) {
            return Result.fail("无权更新该非遗资料");
        }
        int rows = intangibleCultureMapper.update(culture);
        return rows > 0 ? Result.success("更新非遗资料成功") : Result.fail("更新失败");
    }

    @Override
    public Result<String> addCultureInfo(IntangibleCulture culture, Long userId) {
        // 先通过 userId 查到传承人
        Inheritor inheritor = inheritorMapper.selectByUserId(userId);
        if (inheritor == null) {
            return Result.fail("传承人不存在");
        }
        // 设置传承人的 cultureId 为新创建的非遗项目的 id
        int rows = intangibleCultureMapper.insert(culture);
        if (rows > 0) {
            // 更新传承人的 cultureId
            inheritor.setCultureId(culture.getId());
            inheritorMapper.updateInheritor(inheritor);
            return Result.success("添加非遗资料成功");
        }
        return Result.fail("添加失败");
    }

    @Override
    public Result<List<Inheritor>> getAllInheritors() {
        List<Inheritor> list = inheritorMapper.selectAll();
        return Result.success(list);
    }

    @Override
    @Transactional
    public Result<String> auditInheritor(Long id, Integer status) {
        Inheritor inheritor = inheritorMapper.selectById(id);
        if (inheritor == null)
            return Result.fail("申请记录不存在");

        // 1. 更新审核状态
        int rows = inheritorMapper.updateStatus(id, status);
        if (rows <= 0)
            return Result.fail("审核操作失败");

        // 2. 如果通过审核 (status=1)，则更新对应用户的角色为 2 (传承人)
        if (status == 1 && inheritor.getUserId() != null) {
            userMapper.updateRole(inheritor.getUserId(), 2);
        }

        // 3. 发送审核结果通知
        sendAuditNotification(inheritor, status);

        return Result.success("审核操作成功");
    }

    private void sendAuditNotification(Inheritor inheritor, Integer status) {
        try {
            if (inheritor.getUserId() != null) {
                String title;
                String content;
                if (status == 1) {
                    title = "传承人申请已通过";
                    content = "恭喜！您的传承人入驻申请已通过审核，您现在可以登录传承人工作台管理您的资料了。";
                } else if (status == 2) {
                    title = "传承人申请未通过";
                    content = "很抱歉，您的传承人入驻申请未通过审核。如有疑问请联系管理员。";
                } else {
                    return; // 其他状态不通知
                }
                notificationService.createNotification(
                    inheritor.getUserId(),
                    title,
                    content,
                    "AUDIT",
                    inheritor.getId()
                );
            }
        } catch (Exception e) {
            System.err.println("发送审核通知失败: " + e.getMessage());
        }
    }

    @Override
    public Result<String> updateInheritorStatus(Long id, Integer status) {
        int rows = inheritorMapper.updateStatus(id, status);
        return rows > 0 ? Result.success("状态更新成功") : Result.fail("更新失败");
    }

    @Override
    public Result<List<Inheritor>> getApprovedInheritors() {
        List<Inheritor> list = inheritorMapper.selectApproved();
        return Result.success(list);
    }

    @Override
    public Result<String> updateAvatar(Long id, String avatarUrl) {
        if (id == null || avatarUrl == null || avatarUrl.isEmpty()) {
            return Result.fail("传承人ID和头像URL不能为空");
        }
        int rows = inheritorMapper.updateAvatar(id, avatarUrl);
        return rows > 0 ? Result.success("头像更新成功") : Result.fail("头像更新失败");
    }

    @Override
    public Result<String> updateInheritor(Inheritor inheritor) {
        if (inheritor == null || inheritor.getId() == null) {
            return Result.fail("传承人信息和ID不能为空");
        }
        int rows = inheritorMapper.updateInheritor(inheritor);
        return rows > 0 ? Result.success("传承人资料更新成功") : Result.fail("传承人资料更新失败");
    }
}