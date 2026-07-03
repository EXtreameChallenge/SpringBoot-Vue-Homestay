package com.homestay.homestay.controller;

import com.homestay.homestay.common.Res;
import com.homestay.homestay.service.SysMenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 菜单查询（只读，供角色管理分配权限用）
 */
@RestController
@RequestMapping("/sys/menu")
public class SysMenuController {
    @Resource
    private SysMenuService sysMenuService;

    /**
     * 获取菜单树（角色管理弹窗用）
     */
    @GetMapping
    public Res<?> getMenuTree() {
        return Res.success(sysMenuService.getAllTreeMenu());
    }
}
