package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.LicenseDrugPrecursor;

/**
 * Spring Data JPA repository for the LicenseDrugPrecursor entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LicenseDrugPrecursorRepository extends JpaRepository<LicenseDrugPrecursor, UUID> {
    List<LicenseDrugPrecursor> findAllByLicense_Id(UUID licenseId);
}
