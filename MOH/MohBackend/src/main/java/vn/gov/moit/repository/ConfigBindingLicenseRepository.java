package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.ConfigBindingLicense;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;

/**
 * Spring Data JPA repository for the ConfigBindingLicense entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ConfigBindingLicenseRepository extends JpaRepository<ConfigBindingLicense, UUID> {
    List<ConfigBindingLicense> findAllByHinhThucHoSo(HinhThucHoSoEnum hinhThucHoSo);
}
