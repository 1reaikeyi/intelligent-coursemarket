package com.branch.service;

/**
 * 验证码存储
 */
public interface CheckCodeStore {

    /**
     * 保存验证码
     *
     * @param key           验证码标识
     * @param code          验证码文本
     * @param expireSeconds 过期时间（秒）
     */
    void save(String key, String code, long expireSeconds);

    /**
     * 获取验证码文本，不存在或已过期返回 null
     */
    String get(String key);

    /**
     * 删除验证码
     */
    void remove(String key);
}
