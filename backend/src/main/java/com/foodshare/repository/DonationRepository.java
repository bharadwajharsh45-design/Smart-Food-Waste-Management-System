package com.foodshare.repository;

import com.foodshare.model.Donation;
import com.foodshare.model.DonationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    List<Donation> findByStatusOrderByExpiryTimeAsc(DonationStatus status);

    List<Donation> findByStatusInAndExpiryTimeAfterOrderByExpiryTimeAsc(
            List<DonationStatus> statuses, LocalDateTime now);

    List<Donation> findByDonorIdOrderByCreatedAtDesc(Long donorId);

    List<Donation> findAllByOrderByCreatedAtDesc();

    long countByStatus(DonationStatus status);

    @Query("SELECT COALESCE(SUM(d.quantityKg), 0) FROM Donation d")
    Double sumTotalQuantityKg();

    @Query("SELECT COALESCE(SUM(d.quantityKg), 0) FROM Donation d WHERE d.status = :status")
    Double sumQuantityKgByStatus(DonationStatus status);

    @Query("SELECT COALESCE(SUM(d.servingsCount), 0) FROM Donation d WHERE d.status = :status")
    Long sumServingsByStatus(DonationStatus status);
}
