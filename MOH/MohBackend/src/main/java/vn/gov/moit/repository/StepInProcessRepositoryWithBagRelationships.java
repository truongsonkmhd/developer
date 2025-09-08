package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.StepInProcess;

public interface StepInProcessRepositoryWithBagRelationships {
    Optional<StepInProcess> fetchBagRelationships(Optional<StepInProcess> stepInProcess);

    List<StepInProcess> fetchBagRelationships(List<StepInProcess> stepInProcesses);

    Page<StepInProcess> fetchBagRelationships(Page<StepInProcess> stepInProcesses);
}
