package com.brainstudio.paystream.auth.repository;

import com.brainstudio.paystream.auth.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByUsername(String userName);
    Boolean existsByUsername(String username);
}
