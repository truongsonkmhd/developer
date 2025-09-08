package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.StepDoc;

public interface StepDocRepositoryWithBagRelationships {
    Optional<StepDoc> fetchBagRelationships(Optional<StepDoc> stepDoc);

    List<StepDoc> fetchBagRelationships(List<StepDoc> stepDocs);

    Page<StepDoc> fetchBagRelationships(Page<StepDoc> stepDocs);
}
