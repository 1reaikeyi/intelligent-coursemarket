package com.branch.service.login;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全上下文工具：获取当前登录用户
 */
public class SecurityContextParam {

    private SecurityContextParam() {
    }

    /**
     * 获取当前登录主体，未登录时返回 null
     */
    public static LoginUserDetails getLoginUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUserDetails loginUserDetails) {
            return loginUserDetails;
        }
        return null;
    }

    /**
     * 获取当前登录用户，未登录时返回 null
     */
    public static LoginUser getLoginUser() {
        LoginUserDetails loginUserDetails = getLoginUserDetails();
        return loginUserDetails == null ? null : loginUserDetails.getLoginUser();
    }

    /**
     * 获取当前登录用户ID，未登录时返回 null
     */
    public static Long getUserId() {
        LoginUser loginUser = getLoginUser();
        return loginUser == null ? null : loginUser.getUserId();
    }
    /**
     * 获取登录的用户名，未登录时返回 null
     */
    public static String getUsername() {
        LoginUser loginUser = getLoginUser();
        return loginUser == null ? null : loginUser.getUsername();
    }
}
