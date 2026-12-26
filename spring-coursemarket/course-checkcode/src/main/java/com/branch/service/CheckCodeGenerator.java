package com.branch.service;

/**
 * 验证码生成策略
 */
public interface CheckCodeGenerator {

    /**
     * 支持的验证码类型，对应 CheckCodeParam 中的 checkcodeType
     */
    String type();

    /**
     * 生成验证码内容
     */
    Content generate();

    /**
     * 生成结果
     *
     * @param code  验证码文本
     * @param image 图片 Base64，仅图片验证码有值
     */
    record Content(String code, String image) {
    }
}
