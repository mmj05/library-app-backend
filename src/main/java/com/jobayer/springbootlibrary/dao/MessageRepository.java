package com.jobayer.springbootlibrary.dao;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import com.jobayer.springbootlibrary.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

@RepositoryRestResource(exported = false)
public interface MessageRepository extends JpaRepository<Message, Long> {

    Page<Message> findByUserEmail(String userEmail, Pageable pageable);

    Page<Message> findByClosed(boolean closed, Pageable pageable);

    long countByUserEmailAndUserReadFalse(String userEmail);

    long countByAdminReadFalse();

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update Message m set m.userRead = true where m.userEmail = :userEmail and m.userRead = false")
    int markAllReadForUser(@Param("userEmail") String userEmail);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update Message m set m.adminRead = true where m.adminRead = false")
    int markAllReadForAdmin();

}
