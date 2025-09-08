package vn.gov.moit.web.rest.custom.share;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.util.UUID;

@RestController
@RequestMapping("/api/share-data/file-service")
public class FileServiceShareDataController {

    private final Logger log = LoggerFactory.getLogger(FileServiceShareDataController.class);

    private final FileServerUtil fileServerUtil;

    public FileServiceShareDataController(FileServerUtil fileServerUtil) {
        this.fileServerUtil = fileServerUtil;
    }

    @GetMapping("/base64-data/{fileId}")
    public ResponseEntity<IResponseMessage> base64DataByDocumentHistory(@PathVariable("fileId") UUID fileId){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            fileServerUtil.base64File(fileId))
        );
    }
}
