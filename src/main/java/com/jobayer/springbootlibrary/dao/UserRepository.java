package com.jobayer.springbootlibrary.dao;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import com.jobayer.springbootlibrary.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@RepositoryRestResource(exported = false)
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
} 