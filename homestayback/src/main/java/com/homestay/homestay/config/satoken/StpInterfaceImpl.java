package com.homestay.homestay.config.satoken;/**
 * @author:  张喜龙
 * @date:  2022/11/1 16:38
 * @version: 1.0
 * @Description: 
 */

import cn.dev33.satoken.stp.StpInterface;
import com.homestay.homestay.service.SaTokenService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 自定义权限验证接口扩展
 */
@Component    // 保证此类被SpringBoot扫描，完成Sa-Token的自定义权限验证扩展
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private SaTokenService saTokenService;
    /**
     * 解析loginId中的用户ID（支持前后台前缀）
     */
    private Integer parseUserId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        String loginIdStr = loginId.toString();
        if (loginIdStr.contains(":")) {
            loginIdStr = loginIdStr.substring(loginIdStr.indexOf(":") + 1);
        }
        return Integer.valueOf(loginIdStr);
    }

    /**
     * 返回一个账号所拥有的权限码集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {

        List<String> list = new ArrayList<String>();
        Integer userId = parseUserId(loginId);
        if (userId != null) {
            list = saTokenService.getPermissionStr(userId);
        }
        return list;
    }

    /**
     * 返回一个账号所拥有的角色标识集合 (权限与角色可分开校验)
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {

        List<String> list = new ArrayList<String>();
        Integer userId = parseUserId(loginId);
        if (userId != null) {
            list = saTokenService.getRoleList(userId);
        }
        return list;
    }

}
