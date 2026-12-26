package com.branch.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**

 *
 * @author xy
 * @since 2026-12-23
 */
@Getter
@Setter
@TableName("oauth2_authorization_consent")
public class Oauth2AuthorizationConsent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户端内部 ID，联合主键之一
     */
    @TableField("registered_client_id")
    private String registeredClientId;

    /**
     * 用户标识，联合主键之一
     */
    @TableField("principal_name")
    private String principalName;

    /**
     * 用户同意授权的 scope/权限，逗号分隔
     */
    @TableField("authorities")
    private String authorities;
}
