package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.Step;

public interface StepRepositoryWithBagRelationships {
    Optional<Step> fetchBagRelationships(Optional<Step> step);

    List<Step> fetchBagRelationships(List<Step> steps);

    Page<Step> fetchBagRelationships(Page<Step> steps);
}
