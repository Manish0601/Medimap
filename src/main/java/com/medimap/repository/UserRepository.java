package com.medimap.repository;

import com.medimap.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByToken(String token);
    List<User> findByPharmacyId(Long pharmacyId);
    long countByRole(Role role);
}
