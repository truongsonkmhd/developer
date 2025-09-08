package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.OriginCountry;

/**
 * Spring Data JPA repository for the OriginCountry entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OriginCountryRepository extends JpaRepository<OriginCountry, UUID> {
    Optional<OriginCountry> findByCode(String code);
}
