package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.LicenseBorderGate;

/**
 * Spring Data JPA repository for the LicenseBorderGate entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LicenseBorderGateRepository extends JpaRepository<LicenseBorderGate, UUID> {

    List<LicenseBorderGate> findAllByLicenses_Id(UUID licenseId);
}
