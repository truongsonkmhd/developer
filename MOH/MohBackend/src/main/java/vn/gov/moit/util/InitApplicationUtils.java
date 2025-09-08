package vn.gov.moit.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ResourceUtils;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.Process;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.AuthoritiesConstants;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.util.*;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Component
public class InitApplicationUtils {

    DocumentTypeRepository documentTypeRepository;
    ProcessRepository processRepository;
    UserRepository userRepository;
    RoleRepository roleRepository;
    NswStatusRepository nswStatusRepository;
    StatusRepository statusRepository;
    Environment environment;
    PasswordEncoder passwordEncoder;
    WardRepository wardRepository;
    ProvinceRepository provinceRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void initApplicationData() {
        setDefaultTimeZone("Asia/Ho_Chi_Minh");     // set Default timezone
        initNswStatusData();        // khởi tạo dữ liệu NswStatus mặc định
        initStatusData();           // khởi tạo dữ liệu Stastus mặc định
        initDefaultRole();          // khởi tạo dữ liệu Role mặc định (ADMIN_SYSTEM, ADMIN_PROCESS, USER)
        initAdminUserData();        // khởi tạo dữ liệu User mặc định (User ADMIN)
//        initDefaultDocumentType();  // khởi tại thủ tục DocumentType mặc định
        initProvinceData();         // khởi tạo dữ liệu Province mặc định
        initWardData();             // khởi tạo dữ liệu Ward mặc định
    }


    public void setDefaultTimeZone(String timeZone) {
        try {
            TimeZone.setDefault(TimeZone.getTimeZone(timeZone));
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    // khởi tạo dữ liệu NswStatus mặc định
    @Transactional
    public void initNswStatusData() {
        try {
//            String dataStatusDefault = new String(
//                Files.readAllBytes(
//                    Paths.get(environment.getProperty("default-status.default-nsw-status-data-file", "./wdata/nswStatusDefault.json"))
//                ), "utf8"
//            );
            File fileData = ResourceUtils.getFile("classpath:" + environment.getProperty("default-status.default-nsw-status-data-file", "wdata/defaultData/nswStatusDefault.json"));
            String dataStatusDefault = Files.readString(fileData.toPath(), StandardCharsets.UTF_8);

            ObjectMapper objectMapper = new ObjectMapper();
            Set<NswStatus> statusDefault = objectMapper.readValue(dataStatusDefault, new TypeReference<Set<NswStatus>>() {
            });
            statusDefault.forEach(nswStatus -> {
                Optional<NswStatus> statusOptional = this.nswStatusRepository.findByCode(nswStatus.getCode());
                if (!statusOptional.isPresent()) {
                    this.nswStatusRepository.save(nswStatus);
                }
            });
        } catch (IOException ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    // khởi tạo dữ liệu Status mặc định
    @Transactional
    public void initStatusData() {
        try {
//            String dataStatusDefault = new String(
//                Files.readAllBytes(
//                    Paths.get(environment.getProperty("default-status.default-status-data-file", "./wdata/statusDefault.json"))
//                ), "utf8"
//            );
            File fileData = ResourceUtils.getFile("classpath:" + environment.getProperty("default-status.default-status-data-file", "wdata/defaultData/statusDefault.json"));
            String dataStatusDefault = Files.readString(fileData.toPath(), StandardCharsets.UTF_8);
            ObjectMapper objectMapper = new ObjectMapper();
            Set<Status> statusDefault = objectMapper.readValue(dataStatusDefault, new TypeReference<Set<Status>>() {
            });
            statusDefault.forEach(nswStatus -> {
                Optional<Status> statusOptional = this.statusRepository.findByCode(nswStatus.getCode());
                if (!statusOptional.isPresent()) {
                    this.statusRepository.save(nswStatus);
                }
            });
        } catch (IOException ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    // khởi tạo dữ liệu Role mặc định (ADMIN_SYSTEM, ADMIN_PROCESS, USER)
    @Transactional
    public void initDefaultRole() {
        try {
            this.createOrUpdateRoleByCode(AuthoritiesConstants.ADMIN_SYSTEM, AuthoritiesConstants.ADMIN_SYSTEM);
            this.createOrUpdateRoleByCode(AuthoritiesConstants.ADMIN_PROCESS, AuthoritiesConstants.ADMIN_PROCESS);
            this.createOrUpdateRoleByCode(AuthoritiesConstants.NORMAL_USER, AuthoritiesConstants.NORMAL_USER);
            this.createOrUpdateRoleByCode(AuthoritiesConstants.SHARE_DATA, AuthoritiesConstants.SHARE_DATA);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    // khởi tạo dữ liệu User mặc định (User ADMIN)
    @Transactional
    public void initAdminUserData() {
        try {
            String username = environment.getProperty("admin-user-default.username", "ADMIN");
            String fullName = environment.getProperty("admin-user-default.fullName", "ADMIN");
            String password = environment.getProperty("admin-user-default.password", "ADMIN");
            String email = environment.getProperty("admin-user-default.email", "admin@moit.gov.vn");
            String phoneNumber = environment.getProperty("admin-user-default.phone-number", "0987654321");
            User userADMIN = this.userRepository.getByUserNameLeftJoinRole(username).orElse(null);
            if (userADMIN == null) {
                userADMIN = new User();
            }
            userADMIN.setUserName(username);
            userADMIN.setPassword(passwordEncoder.encode(password));
            userADMIN.setFullName(fullName);
            userADMIN.setEmail(email);
            userADMIN.setPhoneNumber(phoneNumber);
            userADMIN.setIsDeleted(false);
            userADMIN.setIsActivated(true);

            Role ADMIN_SYSTEM_ROLE = this.roleRepository.findByCode(AuthoritiesConstants.ADMIN_SYSTEM).orElse(null);
            if (ADMIN_SYSTEM_ROLE == null)
                ADMIN_SYSTEM_ROLE = this.createOrUpdateRoleByCode(AuthoritiesConstants.ADMIN_SYSTEM, AuthoritiesConstants.ADMIN_SYSTEM);
            Set<Role> roles = userADMIN.getRoles();
            roles.add(ADMIN_SYSTEM_ROLE);
            userADMIN.setRoles(roles);
            this.userRepository.save(userADMIN);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    // khởi tạo loại thủ tục mặc định \\
    @Transactional
    public void initDefaultDocumentType() {
        try {
            // tt nhập khẩu \\
            String documentTypeCode = environment.getProperty("document-type-default.import.code");
            String documentTypeName = environment.getProperty("document-type-default.import.name");
            DocumentType documentType = this.documentTypeRepository.findByCode(documentTypeCode).orElse(null);
            if (documentType == null) {
                documentType = new DocumentType();
            }
            documentType.setName(documentTypeName);
            documentType.setCode(documentTypeCode);

            if (documentType.getProcess() != null) {
                Process process = this.processRepository.findById(documentType.getProcess().getId()).orElse(new Process());
                documentType.setProcessCode(process.getCode());
                documentType.setProcessName(process.getName());
            }
            this.documentTypeRepository.save(documentType);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }

        try {
            // tt xuất khẩu \\
            String documentTypeCode = environment.getProperty("document-type-default.export.code");
            String documentTypeName = environment.getProperty("document-type-default.export.name");
            DocumentType documentType = this.documentTypeRepository.findByCode(documentTypeCode).orElse(null);
            if (documentType == null) {
                documentType = new DocumentType();
            }
            documentType.setName(documentTypeName);
            documentType.setCode(documentTypeCode);

            if (documentType.getProcess() != null) {
                Process process = this.processRepository.findById(documentType.getProcess().getId()).orElse(new Process());
                documentType.setProcessCode(process.getCode());
                documentType.setProcessName(process.getName());
            }
            this.documentTypeRepository.save(documentType);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    // utils \\
    @Transactional
    public Role createOrUpdateRoleByCode(String roleCode, String roleName) {
        try {
            if (roleCode == null || roleCode.isBlank()) {
                return null;
            } else {
                Role role = roleRepository.findByCode(roleCode).orElse(null);
                if (role == null) {
                    role = new Role();
                    role.setIsActivated(true);
                    role.setIsDeleted(false);
                    role.setCreatedDate(Instant.now());
                    role.setModifiedDate(Instant.now());
                }
                role.setCode(roleCode);
                role.setName(roleName);
                return this.roleRepository.save(role);
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }
    }

    @Transactional
    public void initProvinceData() {
        try {
            File fileData = ResourceUtils.getFile("classpath:" + environment.getProperty("default-status.default-province-data-file"));
            String dataProvince = Files.readString(fileData.toPath(), StandardCharsets.UTF_8);
            ObjectMapper objectMapper = new ObjectMapper();
            if (!provinceRepository.hasAnyRow()) {
                Set<Province> provinceDefault = objectMapper.readValue(dataProvince, new TypeReference<Set<Province>>() {
                });
                provinceDefault.forEach(province -> {
                    Optional<Province> provinceOptional = this.provinceRepository.findByCode(province.getCode());
                    if (provinceOptional.isEmpty()) {
                        this.provinceRepository.save(province);
                    }
                });
            }
        } catch (IOException ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    @Transactional
    public void initWardData() {
        try {
            File fileData = ResourceUtils.getFile("classpath:" + environment.getProperty("default-status.default-ward-data-file"));
            String dataWard = Files.readString(fileData.toPath(), StandardCharsets.UTF_8);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            if (!wardRepository.hasAnyRow()) {
                Set<Ward> wardDefault = objectMapper.readValue(dataWard, new TypeReference<Set<Ward>>() {
                });
                wardDefault.forEach(ward -> {
                    Optional<Ward> wardOptional = this.wardRepository.findByCode(ward.getCode());
                    if (wardOptional.isEmpty()) {
                        Province province = this.provinceRepository.findByCode(ward.getProvinceCode()).orElseThrow();
                        ward.setProvince(province);
                        this.wardRepository.save(ward);
                    }
                });
            }
        } catch (IOException | EntityNotFoundException ex) {
            log.error(ex.getMessage(), ex);
        }
    }
}
