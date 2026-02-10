package org.example.user_service_phone_ecommerce.repossitory;

import org.example.user_service_phone_ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,String> {
    Optional<User> findByIdAndIsDeletedFalse(String id);
}
