package com.foodshare.repository;

import com.foodshare.model.NGO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NgoRepository extends JpaRepository<NGO, Long> {
    Optional<NGO> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
}
