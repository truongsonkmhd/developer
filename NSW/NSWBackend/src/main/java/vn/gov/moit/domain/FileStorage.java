package vn.gov.moit.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "file_storage")
public class FileStorage {
    @Id
    @GeneratedValue
    private UUID id;
    private String type;
    @Column(name = "file_path")
    private String filePath;
    @Column(name = "original_file_name")
    private String originalFileName;
    @Column(name = "file_extension")
    private String fileExtension;
    @Column(name = "id_file_server")
    private UUID idFileServer;
    private String username;
    @Column(name = "file_size")
    private Long fileSize;
    @Column(name = "modified_date")
    private Instant modifiedDate;
    @Column(name = "name")
    private String name;
}
