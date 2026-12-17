package com.foodshare.repository;

import com.foodshare.model.CollectionRequest;
import com.foodshare.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollectionRequestRepository extends JpaRepository<CollectionRequest, Long> {

    List<CollectionRequest> findByDonationIdOrderByRequestedAtDesc(Long donationId);

    List<CollectionRequest> findByNgoIdOrderByRequestedAtDesc(Long ngoId);

    List<CollectionRequest> findAllByOrderByRequestedAtDesc();

    Optional<CollectionRequest> findByDonationIdAndNgoIdAndStatusIn(
            Long donationId, Long ngoId, List<RequestStatus> statuses);

    List<CollectionRequest> findByDonationIdAndStatus(Long donationId, RequestStatus status);
}
