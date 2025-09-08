package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.ProcessDoc;

public interface ProcessDocRepositoryWithBagRelationships {
    Optional<ProcessDoc> fetchBagRelationships(Optional<ProcessDoc> processDoc);

    List<ProcessDoc> fetchBagRelationships(List<ProcessDoc> processDocs);

    Page<ProcessDoc> fetchBagRelationships(Page<ProcessDoc> processDocs);
}
