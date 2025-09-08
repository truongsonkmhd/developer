package vn.gov.moit.web.rest.custom;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.IDocumentResultService;
import vn.gov.moit.service.dto.custom.request.dashboard.DashBoardRequestDto;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.HttpHeaderUtil;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendRequestDto;

import java.util.UUID;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/documents-result")
public class DocumentResultController {
    private final IDocumentResultService documentResultService;

    @GetMapping("/{documentId}")
    public ResponseEntity<IResponseMessage> getDocResults(@PathVariable UUID documentId, @RequestParam(required = false) String type){
        log.debug("REST request to get list ket qua by documentId: {}", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentResultService.getDocResults(documentId, type)));
    }

    @GetMapping("/base64/{idFileServer}")
    public ResponseEntity<IResponseMessage> getBase64File(@PathVariable UUID idFileServer){
        log.debug("REST request to get base64 file by idFileServer: {}", idFileServer);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentResultService.getBase64(idFileServer)));
    }

    @GetMapping("/download-file/{id}")
    public ResponseEntity<Object> downloadFileResult(@PathVariable UUID id){
        log.debug("REST request to download file result by id: {}",id);
        FileCustomDto fileCustomDto = documentResultService.downloadFileResult(id);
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


    //Thanhqn: tạm thời lưu báo cáo khắc phục vào document history
    @PostMapping("/report-fix")
    public ResponseEntity<IResponseMessage> reportFix(@RequestBody ProcessDocumentDto processDocumentDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentResultService.reportFix(processDocumentDto)));
    }

}
