package com.spring.shoppingcart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.shoppingcart.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByCategoryName(String category);
	List<Product> findByBrandAndName(String brand,String name);
//	List<Product> findByCategoryAndBrand(String category, String brand);
	List<Product> findProductsByName(String name);
	List<Product> findProductsByBrand(String brand);
	Long countProductsByBrandAndName(String brand, String name);

}
