package com.weddingflowers.repository;

import com.weddingflowers.model.Role;
import com.weddingflowers.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // For password reset identity verification - uses custom query for robust matching
    @Query("SELECT u FROM User u WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(:email)) " +
           "AND LOWER(TRIM(u.name)) = LOWER(TRIM(:name)) " +
           "AND TRIM(u.phone) = TRIM(:phone)")
    Optional<User> findByEmailAndNameAndPhoneForReset(@Param("email") String email, 
                                                       @Param("name") String name, 
                                                       @Param("phone") String phone);

    // For finding the owner account by role
    Optional<User> findByRole(Role role);
}

