package vn.iotstar.service;

import vn.iotstar.entity.User;
import vn.iotstar.entity.Role;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User authenticate(String username, String password);
    User register(User user);
    User save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    List<User> findByRole(Role role);
    void deleteById(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}