package com.spring.shoppingcart.service.image;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.spring.shoppingcart.dto.ImageDto;
import com.spring.shoppingcart.model.Image;
import com.spring.shoppingcart.model.Product;

public interface IImageService  {
	
	Image getImageById(Long id);
	void deleteImageById(Long id);
	List<ImageDto> saveImage(List<MultipartFile> files,Long productId);
	void updateImage(MultipartFile file,Long imageId);

}
