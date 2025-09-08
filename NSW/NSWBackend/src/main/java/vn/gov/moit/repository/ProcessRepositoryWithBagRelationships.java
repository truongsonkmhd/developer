package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.Process;

public interface ProcessRepositoryWithBagRelationships {
    Optional<Process> fetchBagRelationships(Optional<Process> process);

    List<Process> fetchBagRelationships(List<Process> processes);

    Page<Process> fetchBagRelationships(Page<Process> processes);
}
