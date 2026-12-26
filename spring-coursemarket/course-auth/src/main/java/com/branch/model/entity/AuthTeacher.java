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
 * @since 2026-12-24
 */
@Getter
@Setter
@TableName("auth_teacher")
public class AuthTeacher implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    /**
     * 用户id
     */
    @TableField("user_id")
    private String userId;

    /**
     * 称呼
     */
    @TableField("name")
    private String name;

    /**
     * 个人简介
     */
    @TableField("intro")
    private String intro;

    /**
     * 个人简历
     */
    @TableField("resume")
    private String resume;

    /**
     * 老师照片
     */
    @TableField("pic")
    private String pic;
}
