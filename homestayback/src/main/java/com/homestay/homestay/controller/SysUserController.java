package com.homestay.homestay.controller;


import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.homestay.homestay.common.Res;
import com.homestay.homestay.config.aop.SysLog;
import com.homestay.homestay.entity.SysUser;
import com.homestay.homestay.service.SysRoleService;
import com.homestay.homestay.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Date;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author zhangxilong
 * @since 2022-11-02 16:33:10
 */
@RestController
@RequestMapping("/sys/user")
public class SysUserController {
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysRoleService sysRoleService;
    /**
     * 用户登录
     */
    @PostMapping("/login")
    @SysLog("user login")
    public Res<?> admin(@RequestBody SysUser sysUser) {

        // 根据用户名查询用户
        SysUser user = sysUserService.getOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, sysUser.getUsername()));
        if (user == null) {
            return Res.error("-1", "用户名或密码错误");
        }
        // 兼容明文和BCrypt两种密码格式
        boolean passwordMatch;
        if (user.getPassword() != null && user.getPassword().startsWith("$2a$")) {
            passwordMatch = BCrypt.checkpw(sysUser.getPassword(), user.getPassword());
        } else {
            passwordMatch = sysUser.getPassword().equals(user.getPassword());
        }
        if (!passwordMatch) {
            return Res.error("-1", "用户名或密码错误");
        }
        if (user.getStatus() == 1) {
            return Res.error("-1", "账户被封禁，请联系管理员");
        }
        if (!sysRoleService.checkStatus(user.getRole())){
            return Res.error("-1", "账号权限角色未启用，请联系管理员");
        }
        Map<String, Object> resultMap = sysUserService.doLogin(user);
        return Res.success(resultMap);
    }

    /**
     * 新增用户
     * */
    @PostMapping
    public Res<?> addAdmin(@Valid @RequestBody SysUser sysUser) {
        boolean b = sysUserService.addOneSysUser(sysUser);
        if (b){
            return Res.success();
        }else {
            return Res.error("-1","添加失败");
        }
    }

    /**
     * 修改操作
     */
    @PutMapping
    public Res<String> update(@Valid @RequestBody SysUser sysUser){
        sysUser.setUpdateTime(new Date());
        boolean b = sysUserService.updateById(sysUser);
        if (b){
            return Res.success();
        }else {
            return Res.error("-1","更新失败");
        }
    }
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Res<?> deleteUser(@PathVariable Long id) {
        boolean b = sysUserService.removeById(id);
        if (b){
            return Res.success();
        }else {
            return Res.error("-1","删除失败");
        }
    }

    /**
     * 分页查询，返回所有用户数据
     */
    @GetMapping()
    public Res<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search) {
        if (pageSize > 1000){
            return Res.error("-1","太大了");
        }
        LambdaQueryWrapper<SysUser> wapper = Wrappers.<SysUser>lambdaQuery();
        if (StrUtil.isNotBlank(search)) {
            wapper.like(SysUser::getUsername, search);
        }
        Page<SysUser> adminPage = sysUserService.page(new Page<>(pageNum, pageSize), wapper);
        return Res.success(adminPage);
    }

    /**
     * 通过ID查询用户
     */
    @GetMapping("/{id}")
    public Res<?> getUserById(@PathVariable Long id) {
        return Res.success(sysUserService.getById(id));
    }

    /**
     * 状态切换控制
     */
    @PutMapping("/status")
    public Res<String> statusHandle(@RequestBody SysUser sysUser){
        boolean b = sysUserService.statusHandle(sysUser);
        if (b){
            return Res.success();
        }else {
            return Res.error("-1","切换失败");
        }
    }

    /**
     * 检查用户名是否重复
     * @param username
     * @return
     */
    @GetMapping("/checkUserName")
    public Res<String> checkUserName(@RequestParam String username){
        boolean b = sysUserService.checkUserName(username);
        if (b){
            return Res.success();
        }else {
            return Res.error("-1","用户名重复");
        }
    }

    /**
     * 用户注册（默认角色为服务员 role=2）
     */
    @PostMapping("/register")
    public Res<?> register(@RequestBody SysUser sysUser) {
        if (StrUtil.isBlank(sysUser.getUsername()) || StrUtil.isBlank(sysUser.getPassword())) {
            return Res.error("-1", "用户名和密码不能为空");
        }
        // 检查用户名是否已存在
        SysUser exist = sysUserService.getOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, sysUser.getUsername()));
        if (exist != null) {
            return Res.error("-1", "用户名已存在");
        }
        sysUser.setRole(2);
        sysUser.setStatus(0);
        sysUser.setCreateTime(new Date());
        sysUser.setUpdateTime(new Date());
        boolean b = sysUserService.save(sysUser);
        if (b) {
            return Res.success();
        } else {
            return Res.error("-1", "注册失败");
        }
    }

    /**
     * 获取个人信息
     */
    @GetMapping("/getUserInfo")
    public Res<?> getUserInfo(){
        SysUser userInfo = sysUserService.getUserInfo();
        if(userInfo != null){
            return Res.success(userInfo);
        }else {
            return Res.error("-1","未登录");
        }
    }
    /**
     * 更新个人信息
     */
    @PutMapping("/updateInfo")
    public Res<String> updateInfo(@RequestBody SysUser sysUser){
        boolean b = sysUserService.updateSysUserInfo(sysUser);
        if (b){
            return Res.success();
        }else {
            return Res.error("-1","更新失败");
        }
    }
}

