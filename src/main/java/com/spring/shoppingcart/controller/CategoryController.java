package com.spring.shoppingcart.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.spring.shoppingcart.exception.AlreadyExistsException;
import com.spring.shoppingcart.exception.ResourceNotFoundException;
import com.spring.shoppingcart.model.Category;
import com.spring.shoppingcart.response.ApiResponse;
import com.spring.shoppingcart.service.category.ICategoryService;
import com.spring.shoppingcart.service.product.IProductService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/categories")
public class CategoryController {

	private final ICategoryService categoryService;

	@GetMapping("/category/{id}")
	public ResponseEntity<ApiResponse> getCategoryById(@PathVariable Long id) {

		try {
			Category category = categoryService.getCategoryById(id);

			return ResponseEntity.ok(new ApiResponse("Category found", category));
		} catch (ResourceNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
		}

	}

	@GetMapping("/all")
	public ResponseEntity<ApiResponse> getAllCategories() {
		try {
			List<Category> category = categoryService.getAllCategories();
			return ResponseEntity.ok(new ApiResponse("found", category));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("No categories found", HttpStatus.INTERNAL_SERVER_ERROR));
		}

	}
	
	@PostMapping("/add")
	public ResponseEntity<ApiResponse> addCategory(@RequestParam Category name){
		
		try {
			Category category = categoryService.addCategory(name);
			return ResponseEntity.ok(new ApiResponse("added", category));
		} catch (AlreadyExistsException e) {
			
			return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(e.getMessage(), null));
		}
		
	}
	
	@GetMapping("/category/{name}/category")
	public ResponseEntity<ApiResponse> getCategoryById(@PathVariable String name) {

		try {
			Category category = categoryService.getCategoryByName(name);

			return ResponseEntity.ok(new ApiResponse("Category found", category));
		} catch (ResourceNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
		}

	}

	
	@DeleteMapping("/category/{id}/delete")
	public ResponseEntity<ApiResponse> deleteCategoryById(@PathVariable Long id) {

		try {
			categoryService.deleteCategory(id);

			return ResponseEntity.ok(new ApiResponse("Category deleted", null));
		} catch (ResourceNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
		}

	}
	
	@PutMapping("/category/{id}/update")
	public ResponseEntity<ApiResponse> updateCategory(@RequestParam Category category,@PathVariable Long id){
		
		try {
			Category UpdateCategory = categoryService.updateCategory(category, id);
			return ResponseEntity.ok(new ApiResponse("updated", UpdateCategory));
		} catch (ResourceNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
		}
		
	}

}
