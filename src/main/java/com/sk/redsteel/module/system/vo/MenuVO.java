package com.sk.redsteel.module.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 当前用户菜单返回对象
 *
 * @author zzy
 */
@Schema(description = "当前用户菜单返回对象")
@Data
public class MenuVO {

    @Schema(description = "菜单ID", example = "10")
    private Long id;

    @Schema(description = "菜单名称", example = "用户管理")
    private String menuName;

    @Schema(description = "权限编码", example = "system:user")
    private String permissionCode;

    @Schema(description = "父级菜单ID", example = "1")
    private Long parentId;

    @Schema(description = "前端路由", example = "/system/user")
    private String path;

    @Schema(description = "子菜单")
    private List<MenuVO> children = new ArrayList<>();
}
