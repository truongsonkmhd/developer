package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.LicenseNumberYear;

/**
 * Spring Data JPA repository for the LicenseNumberYear entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LicenseNumberYearRepository extends JpaRepository<LicenseNumberYear, UUID> {
    Optional<LicenseNumberYear> findByYearAndDocumentTypeCode(Integer year, String documentTypeCode);
}
