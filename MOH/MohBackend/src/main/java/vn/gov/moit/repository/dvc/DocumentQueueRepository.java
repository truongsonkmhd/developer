package vn.gov.moit.repository.dvc;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.dvc.DocumentQueue;

@Repository
public interface DocumentQueueRepository extends JpaRepository<DocumentQueue, String> {
    DocumentQueue findByNswCode(String nswCode);
}
