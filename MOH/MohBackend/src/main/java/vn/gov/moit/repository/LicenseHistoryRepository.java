package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.LicenseHistory;

/**
 * Spring Data JPA repository for the LicenseHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LicenseHistoryRepository extends JpaRepository<LicenseHistory, UUID> {
    //@Query("select licenseHistory from LicenseHistory licenseHistory where licenseHistory.processor.login = ?#{authentication.name}")
    //List<LicenseHistory> findByProcessorIsCurrentUser();
	
	List<LicenseHistory> findAllByLicense_Id(UUID licenseId);
}
