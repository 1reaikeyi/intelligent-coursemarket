package com.branch.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author xy
 * @since 2026-12-22
 */
@Getter
@Setter
@TableName("auth_company")
public class AuthCompany implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    /**
     * 联系人名称
     */
    @TableField("linkname")
    private String linkname;

    /**
     * 名称
     */
    @TableField("name")
    private String name;

    @TableField("mobile")
    private String mobile;

    @TableField("email")
    private String email;

    /**
     * 简介
     */
    @TableField("intro")
    private String intro;

    /**
     * logo
     */
    @TableField("logo")
    private String logo;

    /**
     * 身份证照片
     */
    @TableField("identitypic")
    private String identitypic;

    /**
     * 工具性质
     */
    @TableField("worktype")
    private String worktype;

    /**
     * 营业执照
     */
    @TableField("businesspic")
    private String businesspic;

    /**
     * 企业状态
     */
    @TableField("status")
    private String status;
}
