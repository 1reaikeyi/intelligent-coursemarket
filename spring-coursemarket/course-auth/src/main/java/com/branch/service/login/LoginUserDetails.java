package com.branch.service.login;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Spring Security 登录主体，承载用户信息、角色与权限
 */
@Getter
@Setter
public class LoginUserDetails implements UserDetails, Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户信息 */
    private LoginUser loginUser;

    /** 权限集合：权限标识 permission_code */
    private Set<String> permissions;

    /** 角色集合：角色编码 role_code */
    private Set<String> roles;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (roles != null) {
            roles.forEach(roleCode -> authorities.add(new SimpleGrantedAuthority("ROLE_" + roleCode)));
        }
        if (permissions != null) {
            permissions.forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return loginUser == null ? null : loginUser.getPassword();
    }

    @Override
    public String getUsername() {
        return loginUser == null ? null : loginUser.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 用户状态 0禁用 1启用，未设置状态时按启用处理
     */
    @Override
    public boolean isEnabled() {
        return loginUser == null || !"0".equals(loginUser.getStatus());
    }
}
