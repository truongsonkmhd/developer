package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.CompanyInfo;

/**
 * Spring Data JPA repository for the CompanyInfo entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CompanyInfoRepository extends JpaRepository<CompanyInfo, UUID> {
    Optional<CompanyInfo> findByTaxCode(String taxCode);
    List<CompanyInfo> findAllByTaxCodeIn(Set<String> taxCodeSet);
}
