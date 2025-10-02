package vn.iotstar.service.impl;

import vn.iotstar.entity.User;
import vn.iotstar.entity.Role;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public User authenticate(String username, String password) {
		Optional<User> userOpt = userRepository.findByUsername(username);
		if (userOpt.isPresent()) {
			User user = userOpt.get();
			// So sánh trực tiếp không mã hóa
			if (password.equals(user.getPassword())) {
				return user;
			}
		}
		throw new RuntimeException("Tên đăng nhập hoặc mật khẩu không đúng");
	}

	@Override
	public User register(User user) {
		if (existsByUsername(user.getUsername())) {
			throw new RuntimeException("Username đã tồn tại");
		}
		if (existsByEmail(user.getEmail())) {
			throw new RuntimeException("Email đã tồn tại");
		}
		if (user.getRole() == null) {
			user.setRole(Role.ROLE_USER);
		}

		return userRepository.save(user);
	}

	@Override
	public User save(User user) {
		return userRepository.save(user);
	}

	@Override
	public Optional<User> findById(Long id) {
		return userRepository.findById(id);
	}

	@Override
	public Optional<User> findByUsername(String username) {
		return userRepository.findByUsername(username);
	}

	@Override
	public Optional<User> findByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	@Override
	public List<User> findAll() {
		return userRepository.findAll();
	}

	@Override
	public List<User> findByRole(Role role) {
		return userRepository.findByRole(role);
	}

	@Override
	public void deleteById(Long id) {
		userRepository.deleteById(id);
	}

	@Override
	public boolean existsByUsername(String username) {
		return userRepository.existsByUsername(username);
	}

	@Override
	public boolean existsByEmail(String email) {
		return userRepository.existsByEmail(email);
	}
}