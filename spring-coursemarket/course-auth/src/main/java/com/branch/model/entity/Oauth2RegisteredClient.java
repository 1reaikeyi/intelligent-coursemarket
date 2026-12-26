package com.branch.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author xy
 * @since 2026-12-23
 */
@Getter
@Setter
@TableName("oauth2_registered_client")
public class Oauth2RegisteredClient implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，客户端内部 ID（UUID）
     */
    @TableId("id")
    private String id;

    /**
     * 客户端 ID，如 XcWebApp
     */
    @TableField("client_id")
    private String clientId;

    @TableField("client_id_issued_at")
    private LocalDateTime clientIdIssuedAt;

    /**
     * 客户端密钥（BCrypt）
     */
    @TableField("client_secret")
    private String clientSecret;

    @TableField("client_secret_expires_at")
    private LocalDateTime clientSecretExpiresAt;

    @TableField("client_name")
    private String clientName;

    /**
     * 认证方式，逗号分隔：client_secret_basic,client_secret_post
     */
    @TableField("client_authentication_methods")
    private String clientAuthenticationMethods;

    /**
     * 授权类型，逗号分隔：authorization_code,client_credentials,refresh_token
     */
    @TableField("authorization_grant_types")
    private String authorizationGrantTypes;

    /**
     * 授权码回调地址，逗号分隔
     */
    @TableField("redirect_uris")
    private String redirectUris;

    @TableField("post_logout_redirect_uris")
    private String postLogoutRedirectUris;

    /**
     * 授权范围，逗号分隔：openid,all
     */
    @TableField("scopes")
    private String scopes;

    /**
     * 客户端设置 JSON（是否需授权同意等）
     */
    @TableField("client_settings")
    private String clientSettings;

    /**
     * 令牌设置 JSON（access/refresh 有效期等）
     */
    @TableField("token_settings")
    private String tokenSettings;
}
