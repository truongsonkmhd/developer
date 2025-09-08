package vn.gov.moit.web.rest.custom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.ISignatureInformationCustomService;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.SignatureInformation}.
 */
@RestController
@RequestMapping("/api/signature-informations")
public class SignatureInformationController {

    private final Logger log = LoggerFactory.getLogger(SignatureInformationController.class);

    private static final String ENTITY_NAME = "bctBackendSignatureInformation";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ISignatureInformationCustomService signatureInformationCustomService;

    public SignatureInformationController(
        ISignatureInformationCustomService signatureInformationCustomService
    ) {
        this.signatureInformationCustomService = signatureInformationCustomService;
    }

    @GetMapping("/by-current-user")
    public ResponseEntity<IResponseMessage> getByCurrentUser(){
        log.debug("REST request to get getByCurrentUser(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.signatureInformationCustomService.getByCurrentUser()));
    }

    @PostMapping("/search")
    public ResponseEntity<?> searchThuTuc(@RequestBody SignatureInformationDTO signatureInformationDTO, Pageable pageable){
        PageResponseMessage result = signatureInformationCustomService.searchSignature(signatureInformationDTO,pageable);
        log.debug("REST request to search document have total elements: {}",result.getTotalRecord());
        return ResponseEntity.ok().body(result);
    }

    @GetMapping("/search/normal")
    public ResponseEntity<?> searchThuTucNormal(@RequestParam(required = false) String keyword, Pageable pageable){
        PageResponseMessage result = signatureInformationCustomService.searchSignatureNormal(keyword,pageable);
        log.debug("REST request to search document normal have total elements: {}",result.getTotalRecord());
        return ResponseEntity.ok().body(result);
    }

    @PostMapping("/save")
    public ResponseEntity<IResponseMessage> setSignature(@RequestBody SignatureInformationDTO signatureInformationDTO){
        log.debug("REST request to set signature");
        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(this.signatureInformationCustomService.save(signatureInformationDTO)));
    }

    @PatchMapping("/update")
    public ResponseEntity<IResponseMessage> updateSignature(@RequestBody SignatureInformationDTO signatureInformationDTO){
        log.debug("REST request to update signature");
        return ResponseEntity.ok().body(SuccessResponseMessage.UpdatedSuccess(this.signatureInformationCustomService.update(signatureInformationDTO)));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<IResponseMessage> deleteSignature(@PathVariable UUID id){
        log.debug("REST request to delete signature: {}",id);
        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess(this.signatureInformationCustomService.delete(id)));
    }
}
