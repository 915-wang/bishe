package com.campus.controller;

import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * SPA路由转发控制器 - 将所有前端路由请求转发到index.html
 */
@Controller
public class ForwardController {

    @RequestMapping(value = {
        "/",
        "/home",
        "/login",
        "/register",
        "/posts",
        "/posts/**",
        "/post/**",
        "/notifications",
        "/notifications/**",
        "/profile",
        "/profile/**",
        "/publish",
        "/search",
        "/admin",
        "/admin/**",
        "/dashboard",
        "/dashboard/**"
    })
    public String forward(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/") || uri.startsWith("/uploads/") || uri.startsWith("/static/")) {
            return null;
        }
        return "forward:/index.html";
    }
}
