package vn.iotstar.validator;

import vn.iotstar.entity.Category;
import vn.iotstar.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class CategoryValidator implements Validator {

    @Autowired
    private CategoryService categoryService;

    @Override
    public boolean supports(Class<?> clazz) {
        return Category.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Category category = (Category) target;

        // Kiểm tra tên danh mục tồn tại
        if (category.getName() != null && 
            categoryService.existsByName(category.getName())) {
            
            // Nếu là chỉnh sửa, cần kiểm tra thêm
            if (category.getId() != null) {
                categoryService.findById(category.getId()).ifPresent(existingCategory -> {
                    if (!existingCategory.getName().equals(category.getName())) {
                        errors.rejectValue("name", "category.name.exists", 
                                         "Tên danh mục đã tồn tại");
                    }
                });
            } else {
                errors.rejectValue("name", "category.name.exists", 
                                 "Tên danh mục đã tồn tại");
            }
        }
    }
}