package com.spring.shoppingcart.service.category;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.spring.shoppingcart.exception.AlreadyExistsException;
import com.spring.shoppingcart.exception.ResourceNotFoundException;
import com.spring.shoppingcart.model.Category;
import com.spring.shoppingcart.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryService {
	
	private final CategoryRepository categoryRepository;

	@Override
	public Category getCategoryById(Long id) {
		// TODO Auto-generated method stub
		return categoryRepository.findById(id)
				.orElseThrow(()->new ResourceNotFoundException("Category Not Found"));
	}

	@Override
	public Category getCategoryByName(String name) {
		// TODO Auto-generated method stub
		return categoryRepository.findByName(name);
	}

	@Override
	public List<Category> getAllCategories() {
		// TODO Auto-generated method stub
		return categoryRepository.findAll();
	}

	@Override
	public Category addCategory(Category category) {
		return Optional.of(category).filter(c->!categoryRepository.existsByName(c.getName()))
				.map(categoryRepository::save)
				.orElseThrow(()-> new AlreadyExistsException(category.getName()+"already exists"));
	}

	@Override
	public Category updateCategory(Category category,Long id) {
		return Optional.ofNullable(getCategoryById(id))
				.map(oldCategory->{
					category.setName(oldCategory.getName());
					return categoryRepository.save(oldCategory);
				}).orElseThrow(()-> new ResourceNotFoundException("Category Not Found"));
	}

	@Override
	public void deleteCategory(Long id) {
		categoryRepository.findById(id)
		.ifPresentOrElse(categoryRepository::delete, ()->{
			throw new ResourceNotFoundException("Category Not Found");
		});
	}

}
