package com.branch.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Set;

@Data
@Schema(description = "登录成功返回信息")
public class LoginVO {

    /**
     * 访问令牌
     */
    @Schema(description = "访问令牌")
    private String accessToken;

    /**
     * 令牌类型
     */
    @Schema(description = "令牌类型，请求头格式为 Authorization: Bearer <accessToken>")
    private String tokenType;

    /**
     * 令牌有效期（秒）
     */
    @Schema(description = "令牌有效期，单位秒")
    private Long expiresIn;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 用户类型
     */
    @Schema(description = "用户类型")
    private String utype;

    /**
     * 角色编码集合
     */
    @Schema(description = "角色编码集合")
    private Set<String> roles;

    /**
     * 权限编码集合
     */
    @Schema(description = "权限编码集合")
    private Set<String> permissions;
}
