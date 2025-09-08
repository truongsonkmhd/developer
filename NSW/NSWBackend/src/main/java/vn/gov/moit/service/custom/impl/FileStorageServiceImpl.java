package vn.gov.moit.service.custom.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.moit.domain.FileStorage;
import vn.gov.moit.repository.FileStorageRepository;
import vn.gov.moit.security.SecurityUtils;
import vn.gov.moit.service.custom.IFileStorageService;
import vn.gov.moit.service.dto.custom.FileStorageDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.custom.FileStorageMapper;
import vn.gov.moit.util.exception.StorageLimitExceededException;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements IFileStorageService {
    private final FileServerUtil fileServerUtil;
    private final FileStorageRepository fileStorageRepository;
    private final FileStorageMapper fileStorageMapper;
    private static final long MAX_STORAGE_PER_USER = 100 * 1024 * 1024L; // 100MB

    private final String documentTypeStored = "FILE_STORED";
    private final String nswCodeStored = "nsw_stored";

    // sonkmhd change 04/09/2025
    @Override
    public FileStorageDto uploadToFileStorage(MultipartFile file, String name) {
        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("File cannot be null or empty");
            }
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("File name cannot be null or empty");
            }

            Long fileSize = file.getSize();
            Long usedSize = getSumFileSize();

            if (usedSize + fileSize > MAX_STORAGE_PER_USER) {
                throw new StorageLimitExceededException(
                    String.format("Upload failed: Total storage would exceed 100MB (Current: %.2f MB, File: %.2f MB)",
                        usedSize / (1024.0 * 1024.0), fileSize / (1024.0 * 1024.0)));
            }
           // Long totalFileSize = usedSize + fileSize;

            FileDataDTO fileDataDTO = FileDataDTO.builder()
                .documentType(this.documentTypeStored)
                .nswCode(this.nswCodeStored)
                .fileName(file.getOriginalFilename())
                .base64Data(Base64.getEncoder().encodeToString(file.getBytes()))
                .build();

            FileDataResponse fileDataResponse = fileServerUtil.uploadFile(fileDataDTO);
            FileStorage fileStorageSaved = this.saveToFileStorage(fileDataResponse, fileSize, getUserName(), name);
            return fileStorageMapper.toDto(fileStorageSaved);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // sonkmhd change 04/09/2025
    @Override
    public Long getSumFileSize(){
        return fileStorageRepository.sumFileSizeByUsername(getUserName());
    }
    // sonkmhd change 04/09/2025
    public String getUserName(){
        return SecurityUtils.getCurrentUserLogin()
            .orElseThrow(() -> new EntityNotFoundException("Người dùng không tồn tại"));
    }

    @Override
    public IResponseMessage pageFile(String searchString, Pageable pageable) {
        String username = SecurityUtils.getCurrentUserLogin()
            .orElseThrow(() -> new EntityNotFoundException("Người dùng không tồn tại"));
        String s = searchString == null ? null : "%" + searchString.toUpperCase() + "%";
        Page<FileStorage> query = fileStorageRepository.pageFileStorage(username, s, pageable);
        List<FileStorageDto> result = query.getContent().stream().map(fileStorageMapper::toDto).toList();
        return new PageResponseMessage(query.getPageable().getPageNumber(),query.getSize(),query.getTotalElements(),result);
    }

    @Override
    public void deleteFileStorage(UUID id) {
        FileStorage fileStorage = fileStorageRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("File không tồn tại"));
        boolean deleted = fileServerUtil.deleteFile(fileStorage.getIdFileServer());
        if(deleted){
            fileStorageRepository.deleteById(id);
        }else{
            throw new RuntimeException("Lỗi khi xóa file trên server");
        }
    }

    @Override
    public List<FileStorageDto> listFile() {
        String username = SecurityUtils.getCurrentUserLogin()
            .orElseThrow(() -> new EntityNotFoundException("Người dùng không tồn tại"));
        List<FileStorage> query = fileStorageRepository.listFile(username);
        return fileStorageMapper.toDto(query);
    }

    private FileStorage saveToFileStorage(FileDataResponse fileDataResponse, Long totalFileSize, String username, String name){
        FileStorage fileStorage = new FileStorage();
        fileStorage.setFileExtension(fileDataResponse.getFileExtension());
        fileStorage.setFilePath(fileDataResponse.getFilePath());
        fileStorage.setIdFileServer(fileDataResponse.getId());
        fileStorage.setType(fileDataResponse.getType());
        fileStorage.setOriginalFileName(fileDataResponse.getOriginalFileName());
        fileStorage.setUsername(username);
        fileStorage.setFileSize(totalFileSize);
        fileStorage.setName(name);

        return fileStorageRepository.save(fileStorage);
    }
}
