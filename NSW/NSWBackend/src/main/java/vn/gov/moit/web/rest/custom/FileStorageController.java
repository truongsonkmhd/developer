package vn.gov.moit.web.rest.custom;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.moit.service.custom.IFileStorageService;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/file-storage")
public class FileStorageController {
    private final IFileStorageService fileService;

    // sonkmhd change 04/09/2025
    @GetMapping("/sumFileSize")
    public ResponseEntity<IResponseMessage> getSumFileSize(){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(fileService.getSumFileSize()));
    }

    @PostMapping("/upload")
    public ResponseEntity<IResponseMessage> uploadToStore(
        @RequestParam("file") MultipartFile file,
        @RequestParam String name) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(SuccessResponseMessage.CreatedSuccess(
                fileService.uploadToFileStorage(file, name)
            ));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> getPage(@RequestParam(required = false) String searchString, Pageable pageable){
        return ResponseEntity.ok().body(fileService.pageFile(searchString,pageable));
    }

    @GetMapping("/list")
    public ResponseEntity<IResponseMessage> getList(){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(fileService.listFile()));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<IResponseMessage> deleteFileStorage(@PathVariable UUID id){
        fileService.deleteFileStorage(id);
        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess());
    }
}
