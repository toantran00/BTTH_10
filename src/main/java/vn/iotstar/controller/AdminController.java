package vn.iotstar.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.interceptor.RequireRole;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;
import vn.iotstar.validator.CategoryValidator;
import vn.iotstar.validator.ProductValidator;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryValidator categoryValidator;

    @Autowired
    private ProductValidator productValidator;

    @GetMapping("/dashboard")
    @RequireRole("ROLE_ADMIN")
    public String adminDashboard(Model model) {
        model.addAttribute("categoriesCount", categoryService.findAll().size());
        model.addAttribute("productsCount", productService.findAll().size());
        return "admin/dashboard";
    }

    // CATEGORY MANAGEMENT

    @GetMapping("/categories")
    @RequireRole("ROLE_ADMIN")
    public String manageCategories(Model model) {
        model.addAttribute("categories", categoryService.findAllByOrderByNameAsc());
        model.addAttribute("category", new Category());
        return "admin/categories";
    }

    @PostMapping("/categories")
    @RequireRole("ROLE_ADMIN")
    public String createCategory(@Valid @ModelAttribute Category category,
                                BindingResult bindingResult,
                                Model model) {
        
        categoryValidator.validate(category, bindingResult);

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllByOrderByNameAsc());
            return "admin/categories";
        }

        categoryService.save(category);
        return "redirect:/admin/categories?success";
    }

    @GetMapping("/categories/edit/{id}")
    @RequireRole("ROLE_ADMIN")
    public String showEditCategoryForm(@PathVariable Long id, Model model) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            model.addAttribute("category", category.get());
            model.addAttribute("categories", categoryService.findAllByOrderByNameAsc());
            return "admin/categories";
        }
        return "redirect:/admin/categories?error";
    }

    @GetMapping("/categories/delete/{id}")
    @RequireRole("ROLE_ADMIN")
    public String deleteCategory(@PathVariable Long id) {
        // Kiểm tra xem category có sản phẩm không
        Category category = categoryService.findById(id).orElse(null);
        if (category != null) {
            if (productService.findByCategory(category).isEmpty()) {
                categoryService.deleteById(id);
                return "redirect:/admin/categories?success";
            } else {
                return "redirect:/admin/categories?error=Category có chứa sản phẩm, không thể xóa";
            }
        }
        return "redirect:/admin/categories?error";
    }

    // PRODUCT MANAGEMENT

    @GetMapping("/products")
    @RequireRole("ROLE_ADMIN")
    public String manageProducts(Model model) {
        model.addAttribute("products", productService.findAllByOrderByNameAsc());
        model.addAttribute("categories", categoryService.findAllByOrderByNameAsc());
        model.addAttribute("product", new Product());
        return "admin/products";
    }

    @PostMapping("/products")
    @RequireRole("ROLE_ADMIN")
    public String createProduct(@Valid @ModelAttribute Product product,
                               BindingResult bindingResult,
                               Model model) {
        
        productValidator.validate(product, bindingResult);

        if (bindingResult.hasErrors()) {
            model.addAttribute("products", productService.findAllByOrderByNameAsc());
            model.addAttribute("categories", categoryService.findAllByOrderByNameAsc());
            return "admin/products";
        }

        productService.save(product);
        return "redirect:/admin/products?success";
    }

    @GetMapping("/products/edit/{id}")
    @RequireRole("ROLE_ADMIN")
    public String showEditProductForm(@PathVariable Long id, Model model) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            model.addAttribute("products", productService.findAllByOrderByNameAsc());
            model.addAttribute("categories", categoryService.findAllByOrderByNameAsc());
            return "admin/products";
        }
        return "redirect:/admin/products?error";
    }

    @GetMapping("/products/delete/{id}")
    @RequireRole("ROLE_ADMIN")
    public String deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteById(id);
            return "redirect:/admin/products?success";
        } catch (Exception e) {
            return "redirect:/admin/products?error=Không thể xóa sản phẩm";
        }
    }
}