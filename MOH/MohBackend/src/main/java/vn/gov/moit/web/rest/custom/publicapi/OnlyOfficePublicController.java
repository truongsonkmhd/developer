package vn.gov.moit.web.rest.custom.publicapi;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.IAddressCustomService;
import vn.gov.moit.service.custom.ISupportDocumentCustomService;
import vn.gov.moit.service.dto.custom.request.statistic.AddressSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.util.HttpHeaderUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Province}.
 * REST controller for managing {@link vn.gov.moit.domain.District}.
 * REST controller for managing {@link vn.gov.moit.domain.Ward}.
 */
@RestController
@RequestMapping("/api/public/only-office")
public class OnlyOfficePublicController {

    private final Logger log = LoggerFactory.getLogger(OnlyOfficePublicController.class);

    private static final String ENTITY_NAME = "bctBackendAddress-Province-District-Ward";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ISupportDocumentCustomService supportDocumentCustomService;

    private final FileServerUtil fileServerUtil;

    public OnlyOfficePublicController(ISupportDocumentCustomService supportDocumentCustomService, FileServerUtil fileServerUtil){
        this.supportDocumentCustomService = supportDocumentCustomService;
        this.fileServerUtil = fileServerUtil;
    }

    @PostMapping("/support-documents/edit")
    public ResponseEntity<Map<String, Object>> saveEditSupportDocument(@RequestBody Map<String, Object> payload){
        log.debug("REST request to get saveEditSupportDocument(payload: {}) :", payload);
        this.supportDocumentCustomService.editSupportDocument(payload);
        Map<String, Object> response = new HashMap<>();
        response.put("error", 0);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/file-service/download/{fileId}")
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
