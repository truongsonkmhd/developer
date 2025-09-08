package vn.gov.moit.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_receipt")
public class PaymentReceipt {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue
    private UUID id;

    private String code;

    @Column(name = "receipt_name")
    private String receiptName;

    @Column(name = "nsw_code")
    private String nswCode;

    @Column(name = "pay_receiptDate")
    private Instant payReceiptDate;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "company_code")
    private String companyCode;

    @Column(name = "company_address")
    private String companyAddress;

    private Double amount;

    @Column(name = "amount_name")
    private String amountName;

    @Column(name = "form_pay")
    private String formPay;

    @Column(name = "money_collector")
    private String moneyCollector;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    private String SignerName;

    private String fileName;

    private String idFileServer;

    public PaymentReceipt(UUID id, String code, String receiptName, String nswCode, Instant payReceiptDate, String companyName, String companyCode, String companyAddress, Double amount, String amountName, String formPay, String moneyCollector, Instant createdDate, Instant modifiedDate, String signerName, String fileName, String idFileServer) {
        this.id = id;
        this.code = code;
        this.receiptName = receiptName;
        this.nswCode = nswCode;
        this.payReceiptDate = payReceiptDate;
        this.companyName = companyName;
        this.companyCode = companyCode;
        this.companyAddress = companyAddress;
        this.amount = amount;
        this.amountName = amountName;
        this.formPay = formPay;
        this.moneyCollector = moneyCollector;
        this.createdDate = createdDate;
        this.modifiedDate = modifiedDate;
        SignerName = signerName;
        this.fileName = fileName;
        this.idFileServer = idFileServer;
    }

    public PaymentReceipt() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getReceiptName() {
        return receiptName;
    }

    public void setReceiptName(String receiptName) {
        this.receiptName = receiptName;
    }

    public String getNswCode() {
        return nswCode;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public Instant getPayReceiptDate() {
        return payReceiptDate;
    }

    public void setPayReceiptDate(Instant payReceiptDate) {
        this.payReceiptDate = payReceiptDate;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getAmountName() {
        return amountName;
    }

    public void setAmountName(String amountName) {
        this.amountName = amountName;
    }

    public String getFormPay() {
        return formPay;
    }

    public void setFormPay(String formPay) {
        this.formPay = formPay;
    }

    public String getMoneyCollector() {
        return moneyCollector;
    }

    public void setMoneyCollector(String moneyCollector) {
        this.moneyCollector = moneyCollector;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getSignerName() {
        return SignerName;
    }

    public void setSignerName(String signerName) {
        SignerName = signerName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getIdFileServer() {
        return idFileServer;
    }

    public void setIdFileServer(String idFileServer) {
        this.idFileServer = idFileServer;
    }
}
