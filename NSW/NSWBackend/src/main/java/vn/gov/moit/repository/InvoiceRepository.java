package vn.gov.moit.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.Invoice;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    Optional<Invoice> findByCode(String code);

    @EntityGraph(attributePaths = {"paymentInfor.document"})
    Page<Invoice> findByPaymentInfor_Document(Document document, Pageable pageable);
}
