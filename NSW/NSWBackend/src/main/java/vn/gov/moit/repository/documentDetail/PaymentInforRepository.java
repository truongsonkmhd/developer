package vn.gov.moit.repository.documentDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.gov.moit.domain.PaymentInfor;

import java.util.Optional;
import java.util.UUID;


public interface PaymentInforRepository extends JpaRepository<PaymentInfor, UUID> {
    Optional<PaymentInfor> findByDocument_Id(UUID id);
}
