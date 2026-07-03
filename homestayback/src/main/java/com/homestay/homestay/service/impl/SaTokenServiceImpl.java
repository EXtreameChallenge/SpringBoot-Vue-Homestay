package com.homestay.homestay.service.impl;

import com.homestay.homestay.entity.SysRole;
import com.homestay.homestay.entity.SysUser;
import com.homestay.homestay.service.SaTokenService;
import com.homestay.homestay.service.SysRoleService;
import com.homestay.homestay.service.SysUserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: 张喜龙
 * @date: 2022/11/1 17:44
 * @version: 1.0
 * @Description:
 */
@Service
public class SaTokenServiceImpl implements SaTokenService {
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysRoleService sysRoleService;

    /**
     * 根据用户ID查询其角色code，查不到返回null
     */
    private String getRoleCode(Integer userId) {
        SysUser sysUser = sysUserService.getById(userId);
        if (sysUser == null) {
            return null;
        }
        SysRole role = sysRoleService.getById(sysUser.getRole());
        if (role == null) {
            return null;
        }
        return role.getCode();
    }

    @Override
    public List getPermissionStr(Integer userId) {
        List<String> list = new ArrayList<String>();
        String roleCode = getRoleCode(userId);
        if (roleCode == null) {
            return list;
        }
        switch (roleCode) {
            case "admin":
                list.add("admin.add");
                list.add("admin.update");
                list.add("admin.get");
                list.add("admin.delete");
                break;
            case "ops":
                list.add("ops.add");
                list.add("ops.update");
                list.add("ops.get");
                list.add("ops.delete");
                break;
            case "customer":
                list.add("customer.view");
                list.add("customer.order");
                break;
            default:
                break;
        }
        return list;
    }

    @Override
    public List getRoleList(Integer userId) {
        List<String> list = new ArrayList<String>();
        String roleCode = getRoleCode(userId);
        if (roleCode == null) {
            return list;
        }
        switch (roleCode) {
            case "admin":
                list.add("admin");
                break;
            case "ops":
                list.add("ops");
                break;
            case "customer":
                list.add("customer");
                break;
            default:
                break;
        }
        return list;
    }


}
