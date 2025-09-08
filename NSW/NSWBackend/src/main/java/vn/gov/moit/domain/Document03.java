package vn.gov.moit.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import vn.gov.moit.config.converter.AdvertisingProductsConverter;
import vn.gov.moit.repository.documentDetail.AbstractDocumentDetail;
import vn.gov.moit.service.dto.custom.AdvertisingProductsDto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "document_03")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Document03 extends AbstractDocumentDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * hình thức quảng cáo
     */
    @Column(name = "advertising_media")
    private String advertisingMedia;

    /**
     * tên giấy tờ tài liệu đi kèm
     */
    @Column(name = "name_documents")
    private String nameDocuments;

    @Lob
    @Column(name = "advertising_products")
    @Convert(converter = AdvertisingProductsConverter.class)
    private List<AdvertisingProductsDto> advertisingProducts = new ArrayList<>();
}
