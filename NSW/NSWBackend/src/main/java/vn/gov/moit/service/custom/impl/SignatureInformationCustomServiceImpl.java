package vn.gov.moit.service.custom.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.SignatureInformation;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.SignatureInformationRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ISignatureInformationCustomService;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.SignatureInformationMapper;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

import java.util.List;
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
    FileServerUtil fileServerUtil;

    @Override
    @Transactional
    public SignatureInformationDTO save(SignatureInformationDTO signatureInformationDTO) {
        log.debug("save(signatureInformationDTO: {}): ", signatureInformationDTO);
        User user = this.jwtService.getCurrentUser();
        SignatureInformation signatureInformation = signatureInformationMapper.toEntity(signatureInformationDTO);
        signatureInformation.setUser(user);
        FileDataDTO fileDataDTO = FileDataDTO.builder()
            .documentType("signature")
            .nswCode(user.getUserName())
            .fileName(signatureInformationDTO.getFileName())
            .base64Data(signatureInformationDTO.getImageSignBase64())
            .build();
        FileDataResponse fileDataResponse = fileServerUtil.uploadFile(fileDataDTO);
        signatureInformation.setIdInFileServer(fileDataResponse.getId());
        signatureInformation.setExtension(FileNameUtils.getExtension(signatureInformationDTO.getFileName()));
        signatureInformation.setStt(signatureInformationRepository.findMaxStt().orElse(0) + 1);
        signatureInformation = signatureInformationRepository.save(signatureInformation);
        return signatureInformationMapper.toDto(signatureInformation);
    }

    @Override
    @Transactional
    public SignatureInformationDTO update(SignatureInformationDTO signatureInformationDTO) {
        log.debug("update(signatureInformationDTO: {}): ", signatureInformationDTO);
        if(signatureInformationDTO.getId() == null || signatureInformationDTO.getIdInFileServer() == null){
            throw new RuntimeException("cập nhật không hợp lệ");
        }
        User user = this.jwtService.getCurrentUser();
        SignatureInformation signatureInformation = signatureInformationMapper.toEntity(signatureInformationDTO);
        FileDataDTO fileDataDTO = FileDataDTO.builder()
            .documentType("signature")
            .nswCode(user.getUserName())
            .fileName(signatureInformationDTO.getFileName())
            .base64Data(signatureInformationDTO.getImageSignBase64())
            .build();
        FileDataResponse fileDataResponse = fileServerUtil.updateFile(signatureInformation.getIdInFileServer(),fileDataDTO);
        signatureInformation.setIdInFileServer(fileDataResponse.getId());
        signatureInformation.setExtension(FileNameUtils.getExtension(signatureInformationDTO.getFileName()));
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

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage searchSignature(SignatureInformationDTO signatureInformationDTO, Pageable pageable) {
        User currentUser = this.jwtService.getCurrentUser();
        String tenChuKy = signatureInformationDTO.getName() == null ? null : "%" + signatureInformationDTO.getName().toUpperCase() + "%";
        String anhChuKy = signatureInformationDTO.getFileName() == null ? null : "%" + signatureInformationDTO.getFileName().toUpperCase() + "%";
        Page<SignatureInformation> query = signatureInformationRepository.searchChuKy(currentUser.getId(),tenChuKy,anhChuKy,pageable);
        //Thanhqn: sửa để lấy thêm tt
        List<SignatureInformationDTO> listDto = query.getContent().stream().map(entity -> {
            SignatureInformationDTO dto = this.signatureInformationMapper.toDto(entity);

            if (entity.getUser() != null) {
                UserDTO userDTO = new UserDTO();
                userDTO.setId(entity.getUser().getId());
                userDTO.setFullName(entity.getUser().getFullName());

                if (entity.getUser().getRank() != null) {
                    RankDTO rankDTO = new RankDTO();
                    rankDTO.setName(entity.getUser().getRank().getName());
                    userDTO.setRank(rankDTO);
                }

                dto.setUser(userDTO);
            }

            return dto;
        }).toList();
        return new PageResponseMessage(query.getPageable().getPageNumber(),query.getPageable().getPageSize(),query.getTotalElements(),listDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage searchSignatureNormal(String keyword, Pageable pageable) {
        User currentUser = this.jwtService.getCurrentUser();
        String k = (keyword == null || keyword.trim().isEmpty())
            ? null
            : "%" + keyword.trim().toUpperCase() + "%";
        Page<SignatureInformation> query = signatureInformationRepository.searchChuKySimple(currentUser.getId(),k,pageable);
        //Thanhqn: sửa để lấy thêm tt
        List<SignatureInformationDTO> listDto = query.getContent().stream().map(entity -> {
            SignatureInformationDTO dto = this.signatureInformationMapper.toDto(entity);

            if (entity.getUser() != null) {
                UserDTO userDTO = new UserDTO();
                userDTO.setId(entity.getUser().getId());
                userDTO.setFullName(entity.getUser().getFullName());

                if (entity.getUser().getRank() != null) {
                    RankDTO rankDTO = new RankDTO();
                    rankDTO.setTextRankSign(entity.getUser().getRank().getTextRankSign());
                    userDTO.setRank(rankDTO);
                }

                dto.setUser(userDTO);
            }

            return dto;
        }).toList();
        return new PageResponseMessage(query.getPageable().getPageNumber(),query.getPageable().getPageSize(),query.getTotalElements(),listDto);
    }

    @Override
    public boolean delete(UUID id) {
        SignatureInformation signatureInformation = signatureInformationRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Chữ ký không tồn tại"));
        boolean isDeleted = fileServerUtil.deleteFile(signatureInformation.getIdInFileServer());
        if(isDeleted){
            signatureInformationRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
