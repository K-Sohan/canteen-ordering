package com.canteen;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/** Sends anyone who is not logged in as admin to the login page. */
public class AdminInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI();
        boolean isLogin = path.equals("/admin/login");
        boolean loggedIn = request.getSession().getAttribute("admin") != null;
        if (!isLogin && !loggedIn) {
            response.sendRedirect("/admin/login");
            return false;
        }
        return true;
    }
}
