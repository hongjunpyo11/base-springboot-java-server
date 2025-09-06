package com.example.base_project.entity;

import com.example.base_project.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(callSuper = false)
@Getter
@Entity // 필수, Class 를 Database Table화 해주는 것이다
@Table(name = "Users") // Table 이름을 명시해주지 않으면 class 이름을 Table 이름으로 대체한다. User -> Postgresql 예약어
public class User extends BaseEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "uuid", nullable = false)
    protected UUID uuid = UUID.randomUUID();

    @Column(name = "email", nullable = false, length = 512)
    private String email;

    @Column(name = "name", nullable = false, length = 32)
    private String name;

    @Column(name = "phoneNumber", nullable = false, length = 32)
    private String phoneNumber;

    @Column(name = "password", nullable = false, length = 60, columnDefinition = "CHAR(60)")
    private String password;
}