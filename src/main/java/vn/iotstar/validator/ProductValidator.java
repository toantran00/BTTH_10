package vn.iotstar.validator;

import vn.iotstar.entity.Product;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class ProductValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Product.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Product product = (Product) target;

        // Kiểm tra giá
        if (product.getPrice() != null && product.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            errors.rejectValue("price", "product.price.invalid", 
                             "Giá sản phẩm phải lớn hơn 0");
        }

        // Kiểm tra số lượng
        if (product.getQuantity() != null && product.getQuantity() < 0) {
            errors.rejectValue("quantity", "product.quantity.invalid", 
                             "Số lượng không được âm");
        }

        // Kiểm tra danh mục
        if (product.getCategory() == null || product.getCategory().getId() == null) {
            errors.rejectValue("category", "product.category.required", 
                             "Danh mục là bắt buộc");
        }
    }
}