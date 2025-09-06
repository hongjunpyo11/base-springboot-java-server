package com.example.base_project.repository;

import com.example.base_project.common.entity.BaseEntity;
import com.example.base_project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUuidAndStatus(UUID uuid, BaseEntity.Status status);
}
