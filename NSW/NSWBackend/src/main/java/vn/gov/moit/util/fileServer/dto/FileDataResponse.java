package vn.gov.moit.util.fileServer.dto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FileDataResponse implements Serializable {

    private UUID id;
    private String type;
    private String nswCode;
    private String filePath;
    private String originalFileName;
    private String fileExtension;
}

