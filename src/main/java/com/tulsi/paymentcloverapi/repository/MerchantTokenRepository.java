package com.tulsi.paymentcloverapi.repository;

import com.tulsi.paymentcloverapi.entity.MerchantToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantTokenRepository extends JpaRepository<MerchantToken, Long> {

    Optional<MerchantToken> findByMerchantId(String merchantId);

    Optional<MerchantToken> findFirstByOrderByUpdatedAtDesc();
}
