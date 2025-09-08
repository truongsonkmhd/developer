package vn.gov.moit.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "document_detail_attachments")
public class DocumentDetailAttachments implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /*
    * id document sở hữu tệp
    * */
    @Column(name = "owner_id")
    private Long ownerId;

    /*
    * tên document sở hữu tệp
    * */
    @Column(name = "owner_type")
    private String ownerType;

    /**
     * tên tệp tin
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * đuôi file
     */
    @Column(name = "extension")
    private String extension;

    /**
     * stt trong document
     */
    @Column(name = "stt")
    private Integer stt;

    /**
     * id trên hệ thống fileServer
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;
}
