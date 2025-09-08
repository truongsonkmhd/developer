package vn.gov.moit.service.dto;

import java.time.Instant;
import java.util.UUID;

public class PaymentReceiptDto {

    private UUID id;

    private String code;

    private String receiptName;

    private String nswCode;

    private Instant payReceiptDate;

    private String companyName;

    private String companyCode;

    private String companyAddress;

    private Double amount;

    private String amountName;

    private String formPay;

    private String moneyCollector;

    private Instant createdDate;

    private Instant modifiedDate;

    private String SignerName;

    private String fileName;

    private String idFileServer;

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
