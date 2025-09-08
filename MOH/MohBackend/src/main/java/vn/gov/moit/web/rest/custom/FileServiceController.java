package vn.gov.moit.web.rest.custom;

import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.HttpHeaderUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;

@RestController
@RequestMapping("/api/file-service")
public class FileServiceController {

    private final Logger log = LoggerFactory.getLogger(FileServiceController.class);

    private final FileServerUtil fileServerUtil;

    public FileServiceController(FileServerUtil fileServerUtil) {
        this.fileServerUtil = fileServerUtil;
    }

    @GetMapping("/base64-data/{fileId}")
    public ResponseEntity<IResponseMessage> base64DataByDocumentHistory(@PathVariable("fileId") UUID fileId) {
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(fileServerUtil.base64File(fileId)));
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Object> download(@PathVariable("fileId") UUID fileId, @RequestParam("fileName") String fileName)
        throws IOException {
        log.debug("REST request to get download(fileId: {}, fileName: {}) :", fileId, fileName);

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, HttpHeaderUtil.encodeFilename(fileName));
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        header.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok()
            .headers(header)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(this.fileServerUtil.ByteArrayResourceById(fileId));
    }
}
