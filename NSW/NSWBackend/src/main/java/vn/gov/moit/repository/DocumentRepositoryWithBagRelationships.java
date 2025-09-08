package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import vn.gov.moit.domain.Document;

public interface DocumentRepositoryWithBagRelationships {
    Optional<Document> fetchBagRelationships(Optional<Document> document);

    List<Document> fetchBagRelationships(List<Document> documents);

    Page<Document> fetchBagRelationships(Page<Document> documents);
}
