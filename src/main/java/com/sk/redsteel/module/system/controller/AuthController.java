package com.sk.redsteel.module.system.controller;

import com.sk.redsteel.common.result.Result;
import com.sk.redsteel.common.enums.ResultCode;
import com.sk.redsteel.common.log.OperationLog;
import com.sk.redsteel.common.log.OperationType;
import com.sk.redsteel.module.system.dto.LoginDTO;
import com.sk.redsteel.module.system.service.SysPermissionService;
import com.sk.redsteel.module.system.vo.CurrentUserVO;
import com.sk.redsteel.module.system.vo.LoginVO;
import com.sk.redsteel.security.JwtUtils;
import com.sk.redsteel.security.LoginUser;
import com.sk.redsteel.security.LoginUserCacheService;
import com.sk.redsteel.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口
 *
 * @author zzy
 */
@Tag(name = "认证模块", description = "登录、退出、当前用户等认证接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/system/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;

    private final JwtUtils jwtUtils;

    private final LoginUserCacheService loginUserCacheService;

    private final SysPermissionService sysPermissionService;

    @OperationLog(module = "认证模块", name = "用户登录", type = OperationType.LOGIN, recordParams = false, recordResult = false)
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO loginDTO) {
        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword());

            LoginUser loginUser = (LoginUser) authenticationManager.authenticate(authenticationToken).getPrincipal();

            String token = jwtUtils.generateToken(loginUser);

            // 缓存登录用户信息
            loginUserCacheService.setLoginUser(loginUser);

            LoginVO loginVO = new LoginVO();
            loginVO.setToken(token);

            return Result.success(loginVO);
        } catch (DisabledException e) {
            return Result.fail(ResultCode.FAIL.getCode(), "用户已被禁用");
        } catch (BadCredentialsException | UsernameNotFoundException e) {
            return Result.fail(ResultCode.FAIL.getCode(), "用户名或密码错误");
        } catch (AuthenticationException e) {
            return Result.fail(ResultCode.FAIL.getCode(), "认证失败，请重试");
        }
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<CurrentUserVO> me() {
        LoginUser loginUser = SecurityUtils.getLoginUser();

        CurrentUserVO vo = new CurrentUserVO();
        vo.setUserId(loginUser.getUserId());
        vo.setUsername(loginUser.getUsername());
        vo.setPermissions(loginUser.getPermissions());
        vo.setMenus(sysPermissionService.listCurrentUserMenus());

        return Result.success(vo);
    }

    @OperationLog(module = "认证模块", name = "退出登录", type = OperationType.LOGOUT, recordResult = false)
    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        if (SecurityUtils.isLogin()) {
            loginUserCacheService.deleteLoginUser(SecurityUtils.getUserId());
        }
        return Result.success();
    }
}
