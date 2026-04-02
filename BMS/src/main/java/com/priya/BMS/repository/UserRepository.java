package com.priya.BMS.repository;


import com.priya.BMS.model.User;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;
//
//public interface UserRepository extends JpaRepository<User, Long>
//{
//
//
//    Optional<User> findByEmail(String email);
//
//    Boolean existingByEmail(String email);
//}


public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);
}
