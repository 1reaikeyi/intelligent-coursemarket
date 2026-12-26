package com.branch.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.branch.mapper.AuthRolePermissionMapper;
import com.branch.model.entity.AuthRolePermission;
import com.branch.service.Iservice.AuthRolePermissionService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 角色权限关联表 服务实现类
 * </p>
 *
 * @author xy
 * @since 2026-12-24
 */
@Service
public class AuthRolePermissionServiceImpl extends ServiceImpl<AuthRolePermissionMapper, AuthRolePermission> implements AuthRolePermissionService {

}
