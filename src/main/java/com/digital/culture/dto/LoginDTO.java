package com.digital.culture.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求参数DTO
 */
@Data
public class LoginDTO {
    @NotBlank(message = "账号（手机号/邮箱）不能为空")
    private String account; // 手机号/邮箱

    @NotBlank(message = "密码不能为空")
    private String password; // 密码
}