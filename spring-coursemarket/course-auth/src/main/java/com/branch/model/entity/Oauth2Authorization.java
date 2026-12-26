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
@TableName("oauth2_authorization")
public class Oauth2Authorization implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("id")
    private String id;

    @TableField("registered_client_id")
    private String registeredClientId;

    /**
     * 用户标识（用户名）
     */
    @TableField("principal_name")
    private String principalName;

    @TableField("authorization_grant_type")
    private String authorizationGrantType;

    @TableField("authorized_scopes")
    private String authorizedScopes;

    /**
     * 授权附加属性（含认证信息），JSON/序列化内容
     */
    @TableField("attributes")
    private String attributes;

    @TableField("state")
    private String state;

    // ---------- 授权码 ----------
    @TableField("authorization_code_value")
    private String authorizationCodeValue;

    @TableField("authorization_code_issued_at")
    private LocalDateTime authorizationCodeIssuedAt;

    @TableField("authorization_code_expires_at")
    private LocalDateTime authorizationCodeExpiresAt;

    @TableField("authorization_code_metadata")
    private String authorizationCodeMetadata;

    // ---------- 访问令牌 ----------
    @TableField("access_token_value")
    private String accessTokenValue;

    @TableField("access_token_issued_at")
    private LocalDateTime accessTokenIssuedAt;

    @TableField("access_token_expires_at")
    private LocalDateTime accessTokenExpiresAt;

    @TableField("access_token_metadata")
    private String accessTokenMetadata;

    @TableField("access_token_type")
    private String accessTokenType;

    @TableField("access_token_scopes")
    private String accessTokenScopes;

    // ---------- OIDC ID Token ----------
    @TableField("oidc_id_token_value")
    private String oidcIdTokenValue;

    @TableField("oidc_id_token_issued_at")
    private LocalDateTime oidcIdTokenIssuedAt;

    @TableField("oidc_id_token_expires_at")
    private LocalDateTime oidcIdTokenExpiresAt;

    @TableField("oidc_id_token_metadata")
    private String oidcIdTokenMetadata;

   

    // ---------- 设备码（暂不使用，保留与官方表结构一致） ----------
    @TableField("user_code_value")
    private String userCodeValue;

    @TableField("user_code_issued_at")
    private LocalDateTime userCodeIssuedAt;

    @TableField("user_code_expires_at")
    private LocalDateTime userCodeExpiresAt;

    @TableField("user_code_metadata")
    private String userCodeMetadata;

    @TableField("device_code_value")
    private String deviceCodeValue;

    @TableField("device_code_issued_at")
    private LocalDateTime deviceCodeIssuedAt;

    @TableField("device_code_expires_at")
    private LocalDateTime deviceCodeExpiresAt;

    @TableField("device_code_metadata")
    private String deviceCodeMetadata;
}
