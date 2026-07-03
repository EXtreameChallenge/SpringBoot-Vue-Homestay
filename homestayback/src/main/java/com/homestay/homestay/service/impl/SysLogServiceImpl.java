package com.homestay.homestay.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.homestay.homestay.entity.SysLogEntity;
import com.homestay.homestay.mapper.SysLogMapper;
import com.homestay.homestay.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhangxilong
 * @since 2022-11-24 15:22:30
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLogEntity> implements SysLogService {

    /**
     * 解析loginId中的用户ID（支持 front: 和 admin: 前缀）
     */
    private Long parseLoginId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        String loginIdStr = loginId.toString();
        if (loginIdStr.contains(":")) {
            loginIdStr = loginIdStr.substring(loginIdStr.indexOf(":") + 1);
        }
        try {
            return Long.valueOf(loginIdStr);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void saveSysLog(SysLogEntity entity) {
        this.save(entity);
    }

    /**
     * 获取当前登录用户的登录日志
     *
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Override
    public Page<SysLogEntity> getLoginLog(Integer pageNum, Integer pageSize) {
        Long operatorId = parseLoginId(StpUtil.getLoginIdDefaultNull());
        if (operatorId != null){
            LambdaQueryWrapper<SysLogEntity> wrapper = Wrappers.<SysLogEntity>lambdaQuery();
            wrapper.eq(SysLogEntity::getOperatorId, operatorId)
                   .eq(SysLogEntity::getUri, "/sys/user/login");
            Page<SysLogEntity> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByDesc(SysLogEntity::getId));
            return page;
        }else {
            return new Page<>(pageNum, pageSize);
        }
    }

    /**
     * 获取前端当前登录用户的登录日志
     *
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Override
    public Page<SysLogEntity> frontLoginLog(Integer pageNum, Integer pageSize) {
        Long operatorId = parseLoginId(StpUtil.getLoginIdDefaultNull());
        if (operatorId != null){
            LambdaQueryWrapper<SysLogEntity> wrapper = Wrappers.<SysLogEntity>lambdaQuery();
            wrapper.eq(SysLogEntity::getOperatorId, operatorId)
                   .eq(SysLogEntity::getUri, "/h/user/login");
            Page<SysLogEntity> page = this.page(new Page<>(pageNum, pageSize), wrapper.orderByDesc(SysLogEntity::getId));
            return page;
        }else {
            return new Page<>(pageNum, pageSize);
        }
    }


}
