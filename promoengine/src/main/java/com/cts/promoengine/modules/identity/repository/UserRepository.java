package com.cts.promoengine.modules.identity.repository;

import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.security.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);
}

