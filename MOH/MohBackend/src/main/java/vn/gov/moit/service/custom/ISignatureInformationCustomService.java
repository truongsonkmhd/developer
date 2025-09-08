package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.SignatureInformationDTO;

import java.util.UUID;

public interface ISignatureInformationCustomService {

    SignatureInformationDTO save(SignatureInformationDTO signatureInformationDTO);

    SignatureInformationDTO update(SignatureInformationDTO signatureInformationDTO);

    SignatureInformationDTO getByUser(UUID userId);

    SignatureInformationDTO getByCurrentUser();
}
