package vn.gov.moit.web.rest.custom;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.gov.moit.service.custom.IDocumentResultService;
import vn.gov.moit.service.custom.IDocumentSupplementReqService;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.HttpHeaderUtil;

import java.util.UUID;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/documents-supplement-req")
public class DocumentSupplementReqController {
    private final IDocumentSupplementReqService documentSupplementReqService;

    @GetMapping("/{documentId}")
    public ResponseEntity<IResponseMessage> getDocResults(@PathVariable UUID documentId){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentSupplementReqService.getDocResults(documentId)));
    }

    @GetMapping("/base64/{idFileServer}")
    public ResponseEntity<IResponseMessage> getBase64File(@PathVariable UUID idFileServer){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentSupplementReqService.getBase64(idFileServer)));
    }

    @GetMapping("/download-file/{id}")
    public ResponseEntity<Object> downloadFileResult(@PathVariable UUID id){
        FileCustomDto fileCustomDto = documentSupplementReqService.downloadFileResult(id);
        if (fileCustomDto == null || fileCustomDto.getBytes() == null) {
            return ResponseEntity.notFound().build();
        }

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, HttpHeaderUtil.encodeFilenameDownload(fileCustomDto.getFileName()));
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        header.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }
}
