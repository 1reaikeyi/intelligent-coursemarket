package com.branch.api;

import com.branch.model.dto.LoginDTO;
import com.branch.model.dto.RegisterDTO;
import com.branch.model.vo.LoginVO;
import com.branch.service.Iservice.AuthUserService;
import com.branch.service.login.LoginService;
import com.branch.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xy
 * @since 2026-12-22
 */
@RestController
@Tag(name = "authorization接口")
public class AuthUserController {
    @Autowired
    private AuthUserService authUserService;
    @Autowired
    private LoginService loginService;

    @Operation(summary = "用户注册")
    @PostMapping("/register/user")
    public Result registerUser(@RequestBody @Valid RegisterDTO registerDTO) {
        loginService.registerUser(registerDTO);
        return Result.success();
    }
    @PostMapping("/register/teacher")
    public Result registerTeacher() {
        return Result.success();
    }
    @PostMapping("/register/company")
    public Result registerCompany() {
        return Result.success();
    }

    
    @Operation(summary = "账号密码登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO loginDTO) {
        return Result.success(loginService.login(loginDTO));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result logout(@AuthenticationPrincipal Jwt jwt) {
        loginService.logout(jwt.getSubject());
        return Result.success("退出成功");
    }
}
