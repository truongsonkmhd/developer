package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.SignatureInformation;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.SignatureInformationRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ISignatureInformationCustomService;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.mapper.SignatureInformationMapper;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class SignatureInformationCustomServiceImpl implements ISignatureInformationCustomService {


    SignatureInformationRepository signatureInformationRepository;
    SignatureInformationMapper signatureInformationMapper;

    JwtService jwtService;

    @Override
    @Transactional
    public SignatureInformationDTO save(SignatureInformationDTO signatureInformationDTO) {
        log.debug("save(signatureInformationDTO: {}): ", signatureInformationDTO);
        SignatureInformation signatureInformation = signatureInformationMapper.toEntity(signatureInformationDTO);
        signatureInformation = signatureInformationRepository.save(signatureInformation);
        return signatureInformationMapper.toDto(signatureInformation);
    }

    @Override
    @Transactional
    public SignatureInformationDTO update(SignatureInformationDTO signatureInformationDTO) {
        log.debug("update(signatureInformationDTO: {}): ", signatureInformationDTO);
        SignatureInformation signatureInformation = signatureInformationMapper.toEntity(signatureInformationDTO);
        signatureInformation = signatureInformationRepository.save(signatureInformation);
        return signatureInformationMapper.toDto(signatureInformation);
    }

    @Override
    @Transactional(readOnly = true)
    public SignatureInformationDTO getByUser(UUID userId) {
        log.debug("getByUser(userId: {}): ", userId);
        Optional<SignatureInformation> signatureInformationList = this.signatureInformationRepository.findAllByUser_Id(userId)
            .stream().findFirst();
        return this.signatureInformationMapper.toDto(signatureInformationList.orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public SignatureInformationDTO getByCurrentUser() {
        log.debug("getByCurrentUser(): ");
        User user = this.jwtService.getCurrentUser();
        Optional<SignatureInformation> signatureInformationList = this.signatureInformationRepository.findAllByUser_Id(user.getId())
            .stream().findFirst();
        return this.signatureInformationMapper.toDto(signatureInformationList.orElse(null));
    }
}
