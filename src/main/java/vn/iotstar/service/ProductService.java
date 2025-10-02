package vn.iotstar.service;

import vn.iotstar.entity.Product;
import vn.iotstar.entity.Category;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    List<Product> findAll();
    Optional<Product> findById(Long id);
    Product save(Product product);
    void deleteById(Long id);
    List<Product> findByCategory(Category category);
    List<Product> findByNameContaining(String name);
    List<Product> findAllByOrderByNameAsc();
}