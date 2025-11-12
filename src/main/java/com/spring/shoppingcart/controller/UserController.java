package com.spring.shoppingcart.controller;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spring.shoppingcart.dto.UserDto;
import com.spring.shoppingcart.exception.AlreadyExistsException;
import com.spring.shoppingcart.exception.ResourceNotFoundException;
import com.spring.shoppingcart.model.User;
import com.spring.shoppingcart.request.CreateUserRequest;
import com.spring.shoppingcart.request.UserUpdateRequest;
import com.spring.shoppingcart.response.ApiResponse;
import com.spring.shoppingcart.service.user.IUserService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/users")
public class UserController {

	private final IUserService userService;
	

	@GetMapping("/{userId}/user")
	public ResponseEntity<ApiResponse> getUserById(@PathVariable Long userId) {

		try {
			User user = userService.getUserById(userId);
			UserDto userDto = userService.convertUsertoDto(user);
			return ResponseEntity.ok(new ApiResponse("user found", userDto));
		} catch (ResourceNotFoundException e) {
			// TODO Auto-generated catch block
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));

		}

	}

	@PostMapping("/add")
	public ResponseEntity<ApiResponse> createUser(@RequestBody CreateUserRequest request) {
		try {
			User user = userService.createUser(request);
			UserDto userDto = userService.convertUsertoDto(user);
			return ResponseEntity.ok(new ApiResponse("user found", userDto));
		} catch (AlreadyExistsException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(e.getMessage(), null));
		}
	}

	@PutMapping("/{userId}/update")
	public ResponseEntity<ApiResponse> updateUser(@RequestBody UserUpdateRequest request, @PathVariable Long userId) {

		try {
			User user = userService.updateUser(request, userId);
			UserDto userDto = userService.convertUsertoDto(user);
			return ResponseEntity.ok(new ApiResponse("user found", userDto));
		} catch (ResourceNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
		}

	}

	@DeleteMapping("/{userId}/delete")
	public ResponseEntity<ApiResponse> deleteUserById(@PathVariable Long userId) {

		try {
			userService.deleteUser(userId);
			return ResponseEntity.ok(new ApiResponse("user found", null));
		} catch (ResourceNotFoundException e) {
			// TODO Auto-generated catch block
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));

		}
		
		
	}
	
	

}
