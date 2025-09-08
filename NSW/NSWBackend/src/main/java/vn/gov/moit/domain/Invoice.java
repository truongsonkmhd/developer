package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "invoice")
public class Invoice implements Serializable {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue
    private UUID id;

    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

    @Column(name = "link")
    private String link;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {
            "document"
        },
        allowSetters = true
    )
    private PaymentInfor paymentInfor;

    @Column(name = "code")
    private String code;

    @Column(name = "message")
    private String message;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "payment_date")
    private Instant paymentDate;

    @Column(name = "is_paid")
    private Boolean isPaid;

    @Column(name = "handler")
    private String handler;

    @Column(name = "payment_code")
    private String paymentCode;

    @Column(name = "phone")
    private String phone;

    @Column(name = "invoice_number")
    private String invoiceNumber;
}
