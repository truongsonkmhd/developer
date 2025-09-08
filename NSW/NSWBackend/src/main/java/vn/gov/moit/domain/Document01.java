package vn.gov.moit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import vn.gov.moit.config.converter.QualityIndicatorsConverter;
import vn.gov.moit.repository.documentDetail.AbstractDocumentDetail;
import vn.gov.moit.domain.interfaces.HasDetailAttachment;
import vn.gov.moit.service.dto.custom.QualityIndicatorsDto;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * thông tin chi tiết hồ sơ của thủ tục 01
 */
@Setter
@Getter
@Entity
@Table(name = "document_01")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Document01 extends AbstractDocumentDetail implements Serializable, HasDetailAttachment {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * số bản công bố sản phẩm
     */
    @Column(name = "product_announcement_number")
    private String productAnnouncementNumber;

    /**
     * số giấy chứng nhận ATTP
     */
    @Column(name = "cert_attp_number")
    private String certATTPNumber;

    /**
     * nơi cấp giấy chứng nhận ATTP
     */
    @Column(name = "cert_attp_issued_by")
    private String certATTPIssuedBy;

    /**
     * ngày cấp giấy chứng nhận ATTP
     */
    @Column(name = "cert_attp_issued_date")
    private Instant certATTPIssuedDate;

    /**
     * tên sản phẩm
     */
    @Column(name = "product_name")
    private String productName;

    /**
     * thành phần: lưu dạng rich text
     */
    @Lob
    @Column(name = "ingredients")
    private String ingredients;

    /**
     * Chỉ số chất lượng: lưu dạng rich text
     */
    @Lob
    @Column(name = "quality_indicators")
    @Convert(converter = QualityIndicatorsConverter.class)
    private List<QualityIndicatorsDto> qualityIndicators = new ArrayList<>();

    /**
     * Thời hạn sử dụng: lưu dạng text
     */
    @Column(name = "product_expiry_date")
    private String productExpiryDate;

    /**
     * Quy cách đóng gói và chất liệu bao bì
     */
    @Size(max = 500)
    @Column(name = "package_info", length = 500)
    private String packageInfo;

    /**
     * Quy chuẩn kỹ thuật quốc gia số
     */
    @Column(name = "national_technical_regulations")
    private String nationalTechnicalRegulations;

    /**
     * Thông tư của các bộ, ngành:
     */
    @Column(name = "circulars_of_ministries_and_branches")
    private String circularsOfMinistriesAndBranches;

    /**
     * Quy chuẩn kỹ thuật địa phương:
     */
    @Column(name = "local_technical_standards")
    private String localTechnicalStandards;

    /**
     * Tiêu chuẩn quốc gia:
     */
    @Column(name = "national_standard")
    private String nationalStandard;

    /**
     * Tiêu chuẩn của Ủy ban tiêu chuẩn thực phẩm quốc tế (Codex), Tiêu chuẩn khu vực, Tiêu chuẩn nước ngoài:
     */
    @Column(name = "international_standards")
    private String internationalStandards;

    /**
     * Tiêu chuẩn nhà sản xuất đính kèm:
     */
    @Column(name = "manufacturer_standards")
    private String manufacturerStandards;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Document01 id(Long id) {
        this.setId(id);
        return this;
    }

    public Document01 certATTPNumber(String certATTPNumber) {
        this.setCertATTPNumber(certATTPNumber);
        return this;
    }

    public Document01 certATTPIssuedBy(String certATTPIssuedBy) {
        this.setCertATTPIssuedBy(certATTPIssuedBy);
        return this;
    }

    public Document01 certATTPIssuedDate(Instant certATTPIssuedDate) {
        this.setCertATTPIssuedDate(certATTPIssuedDate);
        return this;
    }

    public Document01 productName(String productName) {
        this.setProductName(productName);
        return this;
    }

    public Document01 qualityIndicators(List<QualityIndicatorsDto> qualityIndicators) {
        this.setQualityIndicators(qualityIndicators);
        return this;
    }

    public Document01 packageInfo(String packageInfo) {
        this.setPackageInfo(packageInfo);
        return this;
    }

    public Document01 document(Document document){
        this.setDocument(document);
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Document01)) {
            return false;
        }
        return getId() != null && getId().equals(((Document01) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Document01{" +
            "id=" + getId() +
            ", certATTPNumber='" + getCertATTPNumber() + "'" +
            ", certATTPIssuedBy='" + getCertATTPIssuedBy() + "'" +
            ", certATTPIssuedDate='" + getCertATTPIssuedDate() + "'" +
            ", productName='" + getProductName() + "'" +
            ", qualityIndicators='" + getQualityIndicators() + "'" +
            ", packageInfo='" + getPackageInfo() + "'" +
            "}";
    }

    @Override
    public String getDocumentType() {
        return "Document01";
    }
}
