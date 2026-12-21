package com.jobayer.springbootlibrary.dao;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import com.jobayer.springbootlibrary.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

@RepositoryRestResource(exported = false)
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Payment findByUserEmail(String userEmail);
}
