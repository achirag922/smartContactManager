package com.scm.repositories;

import com.scm.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User,String> {

    //custom method add if needed
    Optional<User> findByEmail(String email);

    Optional<User> findByEmailToken(String id);
}
