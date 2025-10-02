package vn.iotstar.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import vn.iotstar.entity.User;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(jakarta.servlet.http.HttpServletRequest request, 
                           HttpServletResponse response, 
                           Object handler) throws Exception {
        
        String requestURI = request.getRequestURI();
        
        // Cho phép truy cập các endpoint công khai
        if (isPublicEndpoint(requestURI)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        
        // Kiểm tra đăng nhập
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect("/login");
            return false;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        
        // Kiểm tra quyền truy cập theo role
        if (!hasPermission(currentUser, requestURI)) {
            response.sendRedirect("/access-denied");
            return false;
        }

        return true;
    }

    private boolean isPublicEndpoint(String requestURI) {
        return requestURI.startsWith("/login") ||
               requestURI.startsWith("/register") ||
               requestURI.startsWith("/css/") ||
               requestURI.startsWith("/js/") ||
               requestURI.startsWith("/images/") ||
               requestURI.equals("/") ||
               requestURI.equals("/access-denied");
    }

    private boolean hasPermission(User user, String requestURI) {
        if (user == null) return false;

        // Admin có quyền truy cập tất cả
        if (user.getRole().name().equals("ROLE_ADMIN")) {
            return true;
        }

        // User chỉ được truy cập các route của user
        if (user.getRole().name().equals("ROLE_USER")) {
            return !requestURI.startsWith("/admin");
        }

        return false;
    }
}