package vn.gov.moit.web.rest.custom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.domain.FileStorage;
import vn.gov.moit.repository.DocumentAttachmentRepository;
import vn.gov.moit.repository.FileStorageRepository;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.util.HttpHeaderUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/file-service")
public class FileServiceController {

    private final Logger log = LoggerFactory.getLogger(FileServiceController.class);
    private final FileServerUtil fileServerUtil;
    private final FileStorageRepository fileStorageRepository;
    private final DocumentAttachmentRepository documentAttachmentRepository;

    public FileServiceController(FileServerUtil fileServerUtil, FileStorageRepository fileStorageRepository, DocumentAttachmentRepository documentAttachmentRepository) {
        this.fileServerUtil = fileServerUtil;
        this.fileStorageRepository = fileStorageRepository;
        this.documentAttachmentRepository = documentAttachmentRepository;
    }

    @GetMapping("/base64-data/{fileId}")
    public ResponseEntity<IResponseMessage> base64DataByDocumentHistory(@PathVariable("fileId") UUID fileId){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            fileServerUtil.base64File(fileId))
        );
    }
    @GetMapping("/download-file/{idFileServer}")
    public ResponseEntity<Object> downloadFile(@PathVariable UUID idFileServer, @RequestParam String fileName){
        log.debug("REST request to download file by id: {}, fileName: {}",idFileServer,fileName);
        ByteArrayResource resource = fileServerUtil.ByteArrayResourceById(idFileServer);

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, HttpHeaderUtil.encodeFilenameDownload(fileName));
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        header.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }
    @DeleteMapping("/delete-file/{idFileServer}")
    public ResponseEntity<IResponseMessage> deleteFile(@PathVariable UUID idFileServer){
        log.debug("REST request to delete file by id: {}",idFileServer);
        Optional<FileStorage> fileStorage = fileStorageRepository.findInFileServer(idFileServer);
        boolean delete = false;
        if(fileStorage.isEmpty()){
            delete = fileServerUtil.deleteFile(idFileServer);
        }
        if(!delete){
            return ResponseEntity.ok().body(ErrorResponseMessage.DeleteFail());
        }

        documentAttachmentRepository.deleteByIdFileServer(idFileServer);

        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess());
    }
}
