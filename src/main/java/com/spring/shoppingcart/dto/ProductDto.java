package com.spring.shoppingcart.dto;

import java.math.BigDecimal;
import java.util.List;

import com.spring.shoppingcart.model.Category;
import com.spring.shoppingcart.model.Image;

import jakarta.persistence.CascadeType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Data
public class ProductDto {
	
	private Long id;
	private String name;
	private String description;
	private BigDecimal price;
	private int inventory;
	private String brand;

	private Category category;

	private List<ImageDto> images;

}
