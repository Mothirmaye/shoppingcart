package com.spring.shoppingcart.service.product;

import java.rmi.AlreadyBoundException;
import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;

import com.spring.shoppingcart.dto.ImageDto;
import com.spring.shoppingcart.dto.ProductDto;
import com.spring.shoppingcart.exception.AlreadyExistsException;
import com.spring.shoppingcart.exception.ProductNotFoundException;
import com.spring.shoppingcart.exception.ResourceNotFoundException;
import com.spring.shoppingcart.model.Category;
import com.spring.shoppingcart.model.Image;
import com.spring.shoppingcart.model.Product;
import com.spring.shoppingcart.repository.CategoryRepository;
import com.spring.shoppingcart.repository.ImageRepository;
import com.spring.shoppingcart.repository.ProductRepository;
import com.spring.shoppingcart.request.AddProductRequest;
import com.spring.shoppingcart.request.ProductUpdateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

	public final ProductRepository productRepository;
	public final CategoryRepository categoryRepository;
	private final ModelMapper modelMapper;
	private final ImageRepository imageRepository;

	@Override
	public Product addProduct(AddProductRequest request) {

		if (productExists(request.getName(), request.getBrand())) {
			throw new AlreadyExistsException(request.getName() + " " + request.getBrand() + "already exists.Update the product instead");
		}

		Category category = Optional.ofNullable(categoryRepository.findByName(request.getCategory().getName()))
				.orElseGet(() -> {
					Category newCategory = new Category(request.getCategory().getName());
					return categoryRepository.save(newCategory);
				});
		request.setCategory(category);
		return productRepository.save(createProduct(request, category));
	}

	private boolean productExists(String name, String brand) { // TODO
		if (productRepository.findProductsByName(name) != null
				&& productRepository.findProductsByBrand(brand) != null) {
			return true;
		}
		return false;

	}

	private Product createProduct(AddProductRequest request, Category category) {
		return new Product(request.getName(), request.getBrand(), request.getPrice(), request.getInventory(),
				request.getDescription(), category);

	}

	@Override
	public Product getProductById(Long id) {
		return productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("product not found"));
	}

	@Override
	public void deleteProductById(Long id) {

		productRepository.findById(id).ifPresentOrElse(productRepository::delete, () -> {
			throw new ProductNotFoundException("Product not found");
		});

	}

	@Override
	public Product updateProduct(ProductUpdateRequest request, Long productId) {

		return productRepository.findById(productId)
				.map(existingProduct -> updateExistingProduct(existingProduct, request)).map(productRepository::save)
				.orElseThrow(() -> new ProductNotFoundException("Product not found"));

	}

	private Product updateExistingProduct(Product existingProduct, ProductUpdateRequest request) {

		existingProduct.setName(request.getName());
		existingProduct.setBrand(request.getBrand());
		existingProduct.setPrice(request.getPrice());
		existingProduct.setInventory(request.getInventory());
		existingProduct.setDescription(request.getDescription());

		Category cateory = categoryRepository.findByName(request.getCategory().getName());
		existingProduct.setCategory(cateory);
		return existingProduct;
	}

	@Override
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	@Override
	public List<Product> getProductsByCategory(String category) {
		return productRepository.findByCategoryName(category);
	}

	@Override
	public List<Product> getProductsByBrand(String brand) {
		return productRepository.findProductsByBrand(brand);
	}

	/*
	 * @Override public List<Product> getProductsByCategoryAndBrand(String category,
	 * String brand) { return
	 * productRepository.findByCategoryAndBrand(category,brand); }
	 */

	@Override
	public List<Product> getProductsByName(String name) {
		return productRepository.findProductsByName(name);
	}

	@Override
	public List<Product> getProductsByBrandAndName(String brand, String name) {
		return productRepository.findByBrandAndName(brand, name);
	}

	@Override
	public Long countProductsByBrandAndName(String brand, String name) {
		return productRepository.countProductsByBrandAndName(brand, name);
	}

	@Override
	public List<ProductDto> getConvertedProducts(List<Product> product) {
		return product.stream().map(this::convertToDto).toList();

	}

	@Override
	public ProductDto convertToDto(Product product) {
		ProductDto productDto = modelMapper.map(product, ProductDto.class);
		List<Image> images = imageRepository.findByProductId(product.getId());
		List<ImageDto> imageDtos = images.stream().map(image -> modelMapper.map(image, ImageDto.class)).toList();
		productDto.setImages(imageDtos);
		return productDto;
	}
}
