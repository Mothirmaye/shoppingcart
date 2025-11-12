package com.spring.shoppingcart.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.spring.shoppingcart.dto.ProductDto;
import com.spring.shoppingcart.exception.AlreadyExistsException;
import com.spring.shoppingcart.exception.ProductNotFoundException;
import com.spring.shoppingcart.exception.ResourceNotFoundException;
import com.spring.shoppingcart.model.Product;
import com.spring.shoppingcart.request.AddProductRequest;
import com.spring.shoppingcart.request.ProductUpdateRequest;
import com.spring.shoppingcart.response.ApiResponse;
import com.spring.shoppingcart.service.product.IProductService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/products")
public class ProductController {
	
	public final IProductService productService;
	
	@GetMapping("/product/{id}/product")
	public ResponseEntity<ApiResponse> getProductById(@PathVariable Long id){
		
		try {
			Product product=  productService.getProductById(id);
			ProductDto productdto = productService.convertToDto(product);
			return ResponseEntity.ok(new ApiResponse("product found", productdto));
		} catch (ResourceNotFoundException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), id));
		}
		
	}
	
	@GetMapping("/all")
	public ResponseEntity<ApiResponse> getAllProducts(){
		List<Product> productsList = productService.getAllProducts();
		
		List<ProductDto> convertedProducts = productService.getConvertedProducts(productsList);
		return ResponseEntity.ok(new ApiResponse("found", convertedProducts));
		
	}
	
	@PostMapping("/add")
	public ResponseEntity<ApiResponse> addProduct(@RequestBody AddProductRequest request){
		try {
			Product product = productService.addProduct(request);
			ProductDto productdto = productService.convertToDto(product);
			return ResponseEntity.ok(new ApiResponse("product added", productdto));
		} catch (AlreadyExistsException e) {
return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(e.getMessage(), null));
		}
		
	}
	
	@PutMapping("/product/{productId}/update")
	public ResponseEntity<ApiResponse> updateProduct(@RequestBody ProductUpdateRequest request,@PathVariable Long productId){
		try {
			Product product = productService.updateProduct(request, productId);
			ProductDto productdto = productService.convertToDto(product);
			return ResponseEntity.ok(new ApiResponse("product updated", productdto));
		} catch (ProductNotFoundException e) {
			
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
		}
	}
	
	@DeleteMapping("/product/{id}/delete")
	public ResponseEntity<ApiResponse> deleteProductById(@PathVariable Long id){
		try {
			productService.deleteProductById(id);
			return ResponseEntity.ok(new ApiResponse("deleted", id));
		} catch (ProductNotFoundException e) {
return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
		}
	}
	
	@GetMapping("/product/by/brand-and-name")
	public ResponseEntity<ApiResponse> getProductsByBrandAndName(@RequestParam String brand, @RequestParam String name){
		try {
			List<Product> productList = productService.getProductsByBrandAndName(brand, name);
			List<ProductDto> convertedProducts = productService.getConvertedProducts(productList);
			if(convertedProducts.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("product empty", null));
			}
			return ResponseEntity.ok(new ApiResponse("product found", convertedProducts));
		} catch (Exception e) {
return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(e.getMessage(), null));
		}
	}
	
	/*
	 * @GetMapping("/product/by/category-and-brand") public
	 * ResponseEntity<ApiResponse> getProductsByCategoryAndBrand(@RequestParam
	 * String category, @RequestParam String brand){ try { List<Product> productList
	 * = productService.getProductsByCategoryAndBrand(category, brand);
	 * if(productList.isEmpty()) { return
	 * ResponseEntity.status(HttpStatus.NOT_FOUND).body(new
	 * ApiResponse("product empty", null)); } return ResponseEntity.ok(new
	 * ApiResponse("product found", productList)); } catch (Exception e) { return
	 * ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new
	 * ApiResponse(e.getMessage(), null)); } }
	 */
	
	@GetMapping("/product/{name}/products")
	public ResponseEntity<ApiResponse> getProductsByName(@PathVariable String name){
		try {
			List<Product> productList = productService.getProductsByName(name);
			List<ProductDto> convertedProducts = productService.getConvertedProducts(productList);
			
			if(convertedProducts.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("product empty", null));
			}
			return ResponseEntity.ok(new ApiResponse("product found", convertedProducts));
		} catch (Exception e) {
			
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(e.getMessage(), null));
		}
	}

	@GetMapping("/product/by-brand")
	public ResponseEntity<ApiResponse> getProductsByBrand(@RequestParam String brand){
		try {
			List<Product> productList = productService.getProductsByBrand(brand);
			List<ProductDto> convertedProducts = productService.getConvertedProducts(productList);
			if(convertedProducts.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("product empty", null));
			}
			return ResponseEntity.ok(new ApiResponse("product found", convertedProducts));
		} catch (Exception e) {
			
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(e.getMessage(), null));
		}
	}
	
	@GetMapping("/product/{category}/all/products")
	public ResponseEntity<ApiResponse> getProductsByCategory(@PathVariable String category){
		try {
			List<Product> productList = productService.getProductsByCategory(category);
			List<ProductDto> convertedProducts = productService.getConvertedProducts(productList);
			
			if(convertedProducts.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("product not found", null));
			}
			return ResponseEntity.ok(new ApiResponse("product found", convertedProducts));
		} catch (Exception e) {
			
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(e.getMessage(), null));
		}
	}
	
	@GetMapping("/product/count/by-brand/and-name")
    public ResponseEntity<ApiResponse> countProductsByBrandAndName(@RequestParam String brand, @RequestParam String name) {
        try {
            var productCount = productService.countProductsByBrandAndName(brand, name);
            return ResponseEntity.ok(new ApiResponse("Product count!", productCount));
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponse(e.getMessage(), null));
        }
    }
}
