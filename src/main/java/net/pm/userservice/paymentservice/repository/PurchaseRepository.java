package net.pm.userservice.paymentservice.repository;
import jakarta.transaction.Transactional;
import net.pm.userservice.paymentservice.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    Optional<Purchase> findByStripeSessionId(String sessionId);

    List<Purchase> findByUserIdAndPaidTrue(String userId);

    List<Purchase> findByPaidTrue();
    @Modifying
    @Query(value = "UPDATE purchases SET paid = true, customer_email = :customerEmail WHERE stripe_session_id = :sessionId", nativeQuery = true)
    int markPaid(@Param("sessionId") String sessionId, @Param("customerEmail") String customerEmail);

}