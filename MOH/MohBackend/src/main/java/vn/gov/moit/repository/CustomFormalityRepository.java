package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.CustomFormality;

/**
 * Spring Data JPA repository for the CustomFormality entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CustomFormalityRepository extends JpaRepository<CustomFormality, UUID> {
    Optional<CustomFormality> findByCode(String code);
}
