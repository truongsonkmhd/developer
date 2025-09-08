package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentContent;

import java.util.UUID;

@Repository
public interface DocumentContentRepository extends JpaRepository<DocumentContent, UUID> {

    DocumentContent findByDocument_Id(UUID id);
}
