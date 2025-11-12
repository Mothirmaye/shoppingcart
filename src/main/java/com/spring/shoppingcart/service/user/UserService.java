package com.spring.shoppingcart.service.user;

import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.spring.shoppingcart.dto.UserDto;
import com.spring.shoppingcart.exception.AlreadyExistsException;
import com.spring.shoppingcart.exception.ResourceNotFoundException;
import com.spring.shoppingcart.model.User;
import com.spring.shoppingcart.repository.UserRespository;
import com.spring.shoppingcart.request.CreateUserRequest;
import com.spring.shoppingcart.request.UserUpdateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService{
	
	private final UserRespository userRespository;
	private final ModelMapper modelMapper;

	@Override
	public User getUserById(Long userId) {
		// TODO Auto-generated method stub
		return userRespository.findById(userId).orElseThrow(()->new ResourceNotFoundException("user not found"));
	}

	@Override
	public User createUser(CreateUserRequest request) {
		// TODO Auto-generated method stub
		return Optional.of(request)
				.filter(user->!userRespository.existsByEmail(request.getEmail()))
				.map(req-> {
					User user = new User();
					user.setEmail(request.getEmail());
					user.setFirstName(request.getFirstName());
					user.setLastName(request.getLastName());
					user.setPassword(request.getPassword());
					return userRespository.save(user);
				}).orElseThrow(()->new AlreadyExistsException("user already exists"));
	}

	@Override
	public User updateUser(UserUpdateRequest request, Long userId) {
		// TODO Auto-generated method stub
		return userRespository.findById(userId).map(existingUser->{
			existingUser.setFirstName(request.getFirstName());
			existingUser.setLastName(request.getLastName());
			return userRespository.save(existingUser);
		}).orElseThrow(()->new ResourceNotFoundException("user not found"));
	}

	@Override
	public void deleteUser(Long userId) {
		// TODO Auto-generated method stub
		userRespository.findById(userId)
		.ifPresentOrElse(userRespository::delete,()-> { throw new ResourceNotFoundException("user not found");});
		
	}

	@Override
	public UserDto convertUsertoDto(User user) {
		return modelMapper.map(user, UserDto.class);
	}
	

}
