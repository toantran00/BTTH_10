package vn.iotstar.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import vn.iotstar.entity.Product;
import vn.iotstar.entity.User;
import vn.iotstar.interceptor.RequireRole;
import vn.iotstar.service.ProductService;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private ProductService productService;

    @GetMapping("/dashboard")
    @RequireRole("ROLE_USER")
    public String userDashboard(Model model, jakarta.servlet.http.HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        model.addAttribute("user", user);
        
        List<Product> products = productService.findAllByOrderByNameAsc();
        model.addAttribute("products", products);
        return "user/dashboard";
    }

    @GetMapping("/profile")
    @RequireRole("ROLE_USER")
    public String userProfile(Model model, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        model.addAttribute("user", user);
        return "user/profile";
    }

    @GetMapping("/products")
    @RequireRole("ROLE_USER")
    public String viewProducts(Model model) {
        List<Product> products = productService.findAllByOrderByNameAsc();
        model.addAttribute("products", products);
        return "user/products";
    }
}