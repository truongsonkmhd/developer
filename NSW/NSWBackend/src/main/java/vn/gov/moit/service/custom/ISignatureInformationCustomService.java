package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;

import java.util.UUID;

public interface ISignatureInformationCustomService {

    SignatureInformationDTO save(SignatureInformationDTO signatureInformationDTO);

    SignatureInformationDTO update(SignatureInformationDTO signatureInformationDTO);

    SignatureInformationDTO getByUser(UUID userId);

    SignatureInformationDTO getByCurrentUser();

    PageResponseMessage searchSignature(SignatureInformationDTO signatureInformationDTO, Pageable pageable);

    PageResponseMessage searchSignatureNormal(String keyword, Pageable pageable);

    boolean delete(UUID id);
}
