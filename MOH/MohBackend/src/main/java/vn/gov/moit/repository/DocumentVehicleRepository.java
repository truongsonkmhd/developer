package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentVehicle;

/**
 * Spring Data JPA repository for the DocumentVehicle entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentVehicleRepository extends JpaRepository<DocumentVehicle, UUID> {

    List<DocumentVehicle> findAllByDocument_Id(UUID documentId);
}
