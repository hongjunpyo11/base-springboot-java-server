package com.example.base_project.domains.user;

import com.example.base_project.common.entity.BaseEntity;
import com.example.base_project.entity.User;
import com.example.base_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

// Service Create, Update, Delete 의 로직 처리
@Transactional
@RequiredArgsConstructor
@Service
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Optional<User> findByUuidAndStatus(UUID userUuid, BaseEntity.Status status) {
        return userRepository.findByUuidAndStatus(userUuid, status);
    }


}
