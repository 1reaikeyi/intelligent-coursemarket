package com.branch.model;

import lombok.Data;

/**
 * 验证码生成结果
 */
@Data
public class CheckCodeResult {

    /**
     * 验证码标识，校验时回传
     */
    private String key;

    /**
     * 验证码类型：number、pic
     */
    private String checkcodeType;

    /**
     * 数字验证码内容，number 类型返回，由调用方通过短信/邮件等方式下发
     */
    private String code;

    /**
     * 图片验证码 Base64，pic 类型返回，已带 data:image/png;base64, 前缀
     */
    private String image;

    /**
     * 有效期（秒）
     */
    private Long expireSeconds;
}
