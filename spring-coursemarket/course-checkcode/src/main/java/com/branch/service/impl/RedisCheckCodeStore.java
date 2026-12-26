package com.branch.service.impl;

import com.branch.constant.CheckcodeConstant;
import com.branch.service.CheckCodeStore;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 基于 Redis 的验证码存储
 */
@Component
public class RedisCheckCodeStore implements CheckCodeStore {

    private final StringRedisTemplate stringRedisTemplate;

    public RedisCheckCodeStore(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void save(String key, String code, long expireSeconds) {
        stringRedisTemplate.opsForValue().set(CheckcodeConstant.KEY_PREFIX + key, code, Duration.ofSeconds(expireSeconds));
    }

    @Override
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(CheckcodeConstant.KEY_PREFIX + key);
    }

    @Override
    public void remove(String key) {
        stringRedisTemplate.delete(CheckcodeConstant.KEY_PREFIX + key);
    }

}
