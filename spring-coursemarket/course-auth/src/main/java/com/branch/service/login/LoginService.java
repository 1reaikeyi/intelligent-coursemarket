package com.branch.service.login;

import cn.hutool.core.bean.BeanUtil;
import com.branch.constant.JwtConstant;
import com.branch.model.dto.LoginDTO;
import com.branch.model.dto.RegisterDTO;
import com.branch.model.vo.LoginVO;
import com.branch.properties.JwtProperties;
import com.branch.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * 登录服务：账号密码认证通过后签发 JWT
 */
@Slf4j
@Service
public class LoginService {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtEncoder jwtEncoder;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private LoginTokenStore loginTokenStore;
    /**
     * 账号密码登录，认证通过后签发访问令牌
     */
    public LoginVO login(LoginDTO loginDTO) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword()));
        } catch (AuthenticationException e) {
            log.error("用户{}登录失败: {}", loginDTO.getUsername(), e.getMessage());
            throw new BaseException("用户名或密码错误");
        }

        LoginUserDetails loginUserDetails = (LoginUserDetails) authentication.getPrincipal();
        LoginUser loginUser = loginUserDetails.getLoginUser();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(loginUser.getUserId().toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(jwtProperties.getTtl()))
                .claim(JwtConstant.ROLES, loginUserDetails.getRoles())
                .claim(JwtConstant.PERMISSIONS, loginUserDetails.getPermissions())
                .build();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

        loginTokenStore.save(loginUser.getUserId().toString(), accessToken, jwtProperties.getTtl());

        LoginVO loginVO = BeanUtil.copyProperties(loginUser, LoginVO.class);
        loginVO.setAccessToken(accessToken);
        loginVO.setTokenType("Bearer");
        loginVO.setExpiresIn(jwtProperties.getTtl().toSeconds());
        loginVO.setRoles(loginUserDetails.getRoles());
        loginVO.setPermissions(loginUserDetails.getPermissions());
        return loginVO;
    }

    /**
     * 退出登录：删除该用户的令牌记录，已签发令牌立即失效
     */
    public void logout(String userId) {
        loginTokenStore.remove(userId);
    }

    public void registerUser(RegisterDTO registerDTO) {
    }
}
