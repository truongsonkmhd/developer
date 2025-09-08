package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.BankInfomation;

/**
 * Spring Data JPA repository for the BankInfomation entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BankInfomationRepository extends JpaRepository<BankInfomation, UUID> {
    Optional<BankInfomation> findOneByDocumentType_Id(UUID documentTypeId);
}
