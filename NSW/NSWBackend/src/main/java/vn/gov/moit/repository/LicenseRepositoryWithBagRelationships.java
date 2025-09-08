package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.License;

public interface LicenseRepositoryWithBagRelationships {
    Optional<License> fetchBagRelationships(Optional<License> license);

    List<License> fetchBagRelationships(List<License> licenses);

    Page<License> fetchBagRelationships(Page<License> licenses);
}
