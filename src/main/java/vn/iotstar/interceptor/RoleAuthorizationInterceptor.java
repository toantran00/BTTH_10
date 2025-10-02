package vn.iotstar.interceptor;

import java.lang.reflect.Method;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import vn.iotstar.entity.User;
@Component
public class RoleAuthorizationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(jakarta.servlet.http.HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler) throws Exception {
        
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();

        // Kiểm tra annotation RequireRole
        RequireRole requireRole = method.getAnnotation(RequireRole.class);
        if (requireRole != null) {
            return checkRoleAuthorization(requireRole.value(), request, response);
        }

        // Kiểm tra annotation RequireAnyRole
        RequireAnyRole requireAnyRole = method.getAnnotation(RequireAnyRole.class);
        if (requireAnyRole != null) {
            return checkAnyRoleAuthorization(requireAnyRole.value(), request, response);
        }

        return true;
    }

    private boolean checkRoleAuthorization(String requiredRole,
                                        HttpServletRequest request,
                                        HttpServletResponse response) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("/login");
            return false;
        }

        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }

        if (!user.getRole().name().equals(requiredRole)) {
            response.sendRedirect("/access-denied");
            return false;
        }

        return true;
    }

    private boolean checkAnyRoleAuthorization(String[] requiredRoles,
                                           HttpServletRequest request,
                                           HttpServletResponse response) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("/login");
            return false;
        }

        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }

        for (String role : requiredRoles) {
            if (user.getRole().name().equals(role)) {
                return true;
            }
        }

        response.sendRedirect("/access-denied");
        return false;
    }
}