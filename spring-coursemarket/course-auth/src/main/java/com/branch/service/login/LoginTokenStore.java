package com.branch.service.login;

import com.branch.constant.RedisPrefixConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class LoginTokenStore {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /** 登录成功：记录该用户当前有效的令牌 jti，后登录会覆盖前一个 */
    public void save(String userId, String jti, Duration ttl) {
        stringRedisTemplate.opsForValue().set(RedisPrefixConstant.COURSE_LOGIN + userId, jti, ttl);
    }

    /** 校验：令牌 jti 必须等于该用户当前记录的 jti */
    public boolean isValid(String userId, String jti) {
        if (userId == null || jti == null) {
            return false;
        }
        return jti.equals(stringRedisTemplate.opsForValue().get(RedisPrefixConstant.COURSE_LOGIN + userId));
    }

    /** 退出/踢人：删除记录，该用户所有已签发令牌立即失效 */
    public void remove(String userId) {
        stringRedisTemplate.delete(RedisPrefixConstant.COURSE_LOGIN + userId);
    }
}
