package vn.iotstar.validator;

import vn.iotstar.entity.User;
import vn.iotstar.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class UserValidator implements Validator {

    @Autowired
    private UserService userService;

    @Override
    public boolean supports(Class<?> clazz) {
        return User.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        User user = (User) target;

        // Kiểm tra confirm password
        if (user.getPassword() != null && user.getConfirmPassword() != null) {
            if (!user.getPassword().equals(user.getConfirmPassword())) {
                errors.rejectValue("confirmPassword", "password.mismatch", 
                                 "Mật khẩu xác nhận không khớp");
            }
        }

        // Kiểm tra username tồn tại
        if (user.getUsername() != null && userService.existsByUsername(user.getUsername())) {
            errors.rejectValue("username", "username.exists", 
                             "Username đã tồn tại");
        }

        // Kiểm tra email tồn tại
        if (user.getEmail() != null && userService.existsByEmail(user.getEmail())) {
            errors.rejectValue("email", "email.exists", 
                             "Email đã tồn tại");
        }

        // Kiểm tra độ mạnh mật khẩu
        if (user.getPassword() != null && user.getPassword().length() < 6) {
            errors.rejectValue("password", "password.weak", 
                             "Mật khẩu phải có ít nhất 6 ký tự");
        }
    }
}