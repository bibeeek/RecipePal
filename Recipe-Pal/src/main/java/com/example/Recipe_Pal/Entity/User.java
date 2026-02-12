package com.example.Recipe_Pal.Entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Entity(name = "users_tbl")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false,unique = true,length = 150,updatable = false)
    private String userName;

    @Email
    @Column(nullable = false,unique = true)
    private String email;


    @Column(nullable = false)
    private String passWord;

    private List<String> roles;

    @CreationTimestamp //@CreationTimestamp automatically sets the field to the current date/time when the entity is first persisted (created).
    private LocalDateTime createdAt;








}
