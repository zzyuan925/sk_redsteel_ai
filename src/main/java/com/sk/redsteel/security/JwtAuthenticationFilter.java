package com.sk.redsteel.security;

import com.sk.redsteel.common.constant.AuthConstants;
import com.sk.redsteel.common.constant.SystemConstants;
import com.sk.redsteel.common.enums.StatusEnum;
import com.sk.redsteel.module.system.entity.SysPermission;
import com.sk.redsteel.module.system.mapper.SysPermissionMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.io.IOException;
import java.util.List;

/**
 * JWT 认证过滤器
 *
 * @author zzy
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    private final LoginUserCacheService loginUserCacheService;

    private final SysPermissionMapper sysPermissionMapper;

    @Value("${redsteel.security.enabled:true}")
    private boolean securityEnabled;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!securityEnabled) {
            setSuperAdminAuthentication();
            filterChain.doFilter(request, response);
            return;
        }

        String token = getToken(request);

        if (!StringUtils.hasText(token) || !jwtUtils.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        Long userId = jwtUtils.getUserId(token);

        LoginUser loginUser = loginUserCacheService.getLoginUser(userId);

        if (loginUser != null && StatusEnum.isEnabled(loginUser.getStatus())) {
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private void setSuperAdminAuthentication() {
        List<String> permissions = sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                        .eq(SysPermission::getStatus, StatusEnum.ENABLED.getCode())
                        .eq(SysPermission::getDeleted, 0))
                .stream()
                .map(SysPermission::getPermissionCode)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();

        LoginUser loginUser = new LoginUser(
                SystemConstants.ADMIN_USER_ID,
                "admin",
                null,
                StatusEnum.ENABLED.getCode(),
                CollectionUtils.isEmpty(permissions) ? List.of() : permissions
        );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    private String getToken(HttpServletRequest request) {
        String authorization = request.getHeader(AuthConstants.AUTHORIZATION_HEADER);

        if (!StringUtils.hasText(authorization)
                || !authorization.startsWith(AuthConstants.TOKEN_PREFIX)) {
            return null;
        }

        return authorization.substring(AuthConstants.TOKEN_PREFIX.length());
    }
}
