package com.branch.service.login;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 登录用户信息，仅保留认证与令牌签发所需的用户字段
 */
@Data
@Schema(description = "登录用户信息")
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 加密后的密码
     */
    private String password;

    /**
     * 用户类型
     */
    private String utype;

    /**
     * 用户状态 0禁用 1启用
     */
    private String status;
}
