package com.spring.shoppingcart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.spring.shoppingcart.model.User;


@Repository
public interface UserRespository extends JpaRepository<User, Long>{

	boolean existsByEmail(String email);

}
