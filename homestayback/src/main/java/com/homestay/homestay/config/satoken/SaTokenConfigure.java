package com.homestay.homestay.config.satoken;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author:  张喜龙
 * @date:  2022/11/1 16:54
 * @version: 1.0
 * @Description:
 */
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {
    // 注册 Sa-Token 拦截器，打开注解式鉴权功能
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 路由拦截鉴权
        registry.addInterceptor(new SaInterceptor(handler -> {
            // 白名单：登录、注册、忘记密码、前台公开接口、文件访问
            SaRouter
                    .match("/**")
                    .notMatch(
                            "/sys/user/login",
                            "/sys/user/register",
                            "/h/user/login",
                            "/h/user/register",
                            "/h/user/resetPassword",
                            "/h/user/resetPwd",
                            "/h/user/checkUserName",
                            "/h/user/checkUserPhone",
                            "/h/room",
                            "/h/room/searchPage",
                            "/h/room/detail",
                            "/h/room/getFreeRoom",
                            "/h/room/getBanner",
                            "/h/room/byName",
                            "/h/room/img",
                            "/h/room/img/**",
                            "/h/order/getComment",
                            "/files/**",
                            "/sa/**",
                            "/report/**"
                    )
                    .check(r -> StpUtil.checkLogin());
        })).addPathPatterns("/**");
    }
}
