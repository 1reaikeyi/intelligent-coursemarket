package com.branch.service.login;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.branch.model.entity.AuthPermission;
import com.branch.model.entity.AuthRole;
import com.branch.model.entity.AuthRolePermission;
import com.branch.model.entity.AuthUser;
import com.branch.model.entity.AuthUserRole;
import com.branch.service.Iservice.AuthPermissionService;
import com.branch.service.Iservice.AuthRolePermissionService;
import com.branch.service.Iservice.AuthRoleService;
import com.branch.service.Iservice.AuthUserRoleService;
import com.branch.service.Iservice.AuthUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 登录认证：按用户名加载用户，并装配其角色与权限
 */
@Service
@RequiredArgsConstructor
public class LoginUserDetailsService implements UserDetailsService {

    private final AuthUserService authUserService;
    private final AuthUserRoleService authUserRoleService;
    private final AuthRoleService authRoleService;
    private final AuthRolePermissionService authRolePermissionService;
    private final AuthPermissionService authPermissionService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AuthUser authUser = authUserService.getOne(
                new LambdaQueryWrapper<AuthUser>().eq(AuthUser::getUsername, username), false);
        if (authUser == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        LoginUser loginUser = BeanUtil.copyProperties(authUser, LoginUser.class);
        loginUser.setUserId(authUser.getId());

        List<AuthRole> roles = listEnabledRoles(authUser.getId().toString());

        LoginUserDetails userDetails = new LoginUserDetails();
        userDetails.setLoginUser(loginUser);
        userDetails.setRoles(roles.stream().map(AuthRole::getRoleCode)
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        userDetails.setPermissions(listEnabledPermissions(roles));
        return userDetails;
    }

    /**
     * 查询用户绑定且状态为启用的角色
     */
    private List<AuthRole> listEnabledRoles(String userId) {
        List<Long> roleIds = authUserRoleService.list(new LambdaQueryWrapper<AuthUserRole>()
                        .eq(AuthUserRole::getUserId, Long.valueOf(userId)))
                .stream()
                .map(AuthUserRole::getRoleId)
                .toList();
        if (roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return authRoleService.listByIds(roleIds).stream()
                .filter(role -> role.getStatus() != null && role.getStatus() == 1)
                .toList();
    }

    /**
     * 查询角色绑定且状态为启用的权限编码
     */
    private Set<String> listEnabledPermissions(List<AuthRole> roles) {
        Set<Long> roleIds = roles.stream().map(AuthRole::getId)
                .collect(Collectors.toSet());
        if (roleIds.isEmpty()) {
            return Collections.emptySet();
        }
        List<Long> permissionIds = authRolePermissionService.list(new LambdaQueryWrapper<AuthRolePermission>()
                        .in(AuthRolePermission::getRoleId, roleIds))
                .stream()
                .map(AuthRolePermission::getPermissionId)
                .toList();
        if (permissionIds.isEmpty()) {
            return Collections.emptySet();
        }
        return authPermissionService.listByIds(permissionIds).stream()
                .filter(permission -> permission.getStatus() != null && permission.getStatus() == 1)
                .map(AuthPermission::getPermissionCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
