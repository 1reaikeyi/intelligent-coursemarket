package com.branch.service.impl;


import com.branch.mapper.AuthUserMapper;
import com.branch.model.entity.AuthUser;
import com.branch.service.Iservice.AuthUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xy
 * @since 2026-12-22
 */
@Service
public class AuthUserServiceImpl extends ServiceImpl<AuthUserMapper, AuthUser> implements AuthUserService {
}
