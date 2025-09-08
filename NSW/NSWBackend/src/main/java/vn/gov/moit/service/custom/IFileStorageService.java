package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.moit.service.dto.custom.FileStorageDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.UUID;

public interface IFileStorageService {
    FileStorageDto uploadToFileStorage (MultipartFile multipartFile, String name);
    IResponseMessage pageFile(String searchString, Pageable pageable);
    void deleteFileStorage(UUID id);
    List<FileStorageDto> listFile();
    Long getSumFileSize();
}
