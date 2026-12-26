package com.branch.service;

import com.branch.model.CheckCodeParam;
import com.branch.model.CheckCodeResult;

/**
 * 验证码业务接口
 */
public interface CheckcodeService {

    /**
     * 根据参数中的类型生成验证码，并写入 Redis
     *
     * @param params 验证码参数，checkcodeType 取 number / pic
     * @return 验证码结果，number 类型返回 code，pic 类型返回图片 Base64
     */
    CheckCodeResult generate(CheckCodeParam params);

    /**
     * 校验验证码，校验后立即失效（一次性使用）
     *
     * @param key  生成验证码时返回的标识
     * @param code 用户输入的验证码
     * @return 是否校验通过
     */
    boolean verify(String key, String code);
}
