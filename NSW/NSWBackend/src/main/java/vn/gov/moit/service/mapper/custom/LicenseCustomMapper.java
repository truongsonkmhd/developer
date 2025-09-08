package vn.gov.moit.service.mapper.custom;

import com.google.common.base.Strings;
import org.mapstruct.*;
import org.springframework.beans.BeanUtils;
import vn.gov.moit.domain.*;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.mapper.EntityMapper;
import vn.gov.moit.util.DateTimeUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface LicenseCustomMapper extends EntityMapper<CreateOrUpdateLicenseDto, License> {

    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "borderGateLists", source = "borderGateLists", qualifiedByName = "borderGateIdSet")
    @Mapping(target = "drugPrecursorLists", source = "drugPrecursorLists", qualifiedByName = "drugPrecursorIdSet")
    CreateOrUpdateLicenseDto toDto(License s);

//    @Mapping(target = "removeBorderGateList", ignore = true)
//    License toEntity(CreateOrUpdateLicenseDto licenseDTO);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("borderGateId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseBorderGateDTO toDtoBorderGateId(LicenseBorderGate licenseBorderGate);

    @Named("drugPrecursorId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDrugPrecursorDTO toDtoDrugPrecursor(LicenseDrugPrecursor licenseDrugPrecursor);

    @Named("borderGateIdSet")
    default List<LicenseBorderGateDTO> toDtoBorderGateIdSet(Set<LicenseBorderGate> borderGate) {
        return borderGate.stream().map(this::toDtoBorderGateId).collect(Collectors.toList());
    }

    @Named("drugPrecursorIdSet")
    default List<LicenseDrugPrecursorDTO> toDtoDrugPrecursorIdSet(Set<LicenseDrugPrecursor> licenseDrugPrecursors) {
        return licenseDrugPrecursors.stream().map(this::toDtoDrugPrecursor).collect(Collectors.toList());
    }

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "borderGateLists", source = "borderGateLists", qualifiedByName = "borderGateIdSetEntity")
    @Mapping(target = "drugPrecursorLists", source = "drugPrecursorLists", qualifiedByName = "drugPrecursorIdSetEntity")
    @Mapping(target = "removeBorderGateList", ignore = true)
    License toEntity(CreateOrUpdateLicenseDto licenseDTO);

    /**
     * hàm thực hiện convert từ DTO (CreateOrUpdateLicenseDto) sang ENTITY (License): có cả dữ liệu tiền chất và cửa khảu
     * @param licenseDTO    : thong tin DTO
     * @return          : Entity tương ứng bao gồm cả dữ liệu tiền chât và dữ liệu của khẩu
     */
    @Named(value = "myCustom")
    default License toEntityFullData(CreateOrUpdateLicenseDto licenseDTO){
        License license = this.toEntity(licenseDTO);
        // lấy thông tin tiền chất và thông tin của khẩu
        // thông tin tiền chất
        if(licenseDTO.getDrugPrecursorLists() != null && !licenseDTO.getDrugPrecursorLists().isEmpty()){
            license.setDrugPrecursorLists(licenseDTO.getDrugPrecursorLists().stream().map(licenseDrugPrecursorDTO -> {
                LicenseDrugPrecursor licenseDrugPrecursor = new LicenseDrugPrecursor();
                BeanUtils.copyProperties(licenseDrugPrecursorDTO, licenseDrugPrecursor);
                return licenseDrugPrecursor;
            }).collect(Collectors.toSet()));
        }
        if(licenseDTO.getBorderGateLists() != null && !licenseDTO.getBorderGateLists().isEmpty() ){
            license.setBorderGateLists(licenseDTO.getBorderGateLists().stream().map(licenseBorderGateDTO -> {
                LicenseBorderGate licenseBorderGate = new LicenseBorderGate();
                BeanUtils.copyProperties(licenseBorderGateDTO, licenseBorderGate);
                return licenseBorderGate;
            }).collect(Collectors.toSet()));
        }
        // thông tin từ ngày đến ngày số lần \\
        try {
            // tạo string: Nhập/Xuất khẩu từ ngày ... đến ngày ...
            if(Strings.isNullOrEmpty(licenseDTO.getImExportDateAndNumberOfTimes())){
                DateTimeFormatter dateTimeFormatter = DateTimeUtil.getDateTimeFormatterFactory().createDateTimeFormatter(DateTimeUtil.NGAYTHANGNAM_FORMATTER, DateTimeUtil.VIETNAM_TIMEZONE);
                if (license.getImExportNumberOfTimes() != null) {
                    license.setImExportDateAndNumberOfTimes(
                        String.format("từ ngày %s đến ngày %s với số lần là %s lần",
                            dateTimeFormatter.format(license.getImExportStartDate()),
                            dateTimeFormatter.format(license.getImExportEndDate()),
                            license.getImExportNumberOfTimes()
                        )
                    );
                } else {
                    license.setImExportDateAndNumberOfTimes("Theo yêu cầu của công ty");
                }
            }
        }catch (Exception ex){}
        return license;
    }


    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO documentDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("borderGateIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseBorderGate toBorderGateId(LicenseBorderGateDTO licenseBorderGateDTO);

    @Named("drugPrecursorIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDrugPrecursor toDrugPrecursor(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO);

    @Named("borderGateIdSetEntity")
    default Set<LicenseBorderGate> toBorderGateIdSet(List<LicenseBorderGateDTO> licenseBorderGateDTOS) {
        return licenseBorderGateDTOS.stream().map(this::toBorderGateId).collect(Collectors.toSet());
    }

    @Named("drugPrecursorIdSetEntity")
    default Set<LicenseDrugPrecursor> toDrugPrecursorIdSet(List<LicenseDrugPrecursorDTO> licenseDrugPrecursorDTOS) {
        return licenseDrugPrecursorDTOS.stream().map(this::toDrugPrecursor).collect(Collectors.toSet());
    }


    @Override
    default void partialUpdate(License entity, CreateOrUpdateLicenseDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "borderGateLists", source = "borderGateLists", qualifiedByName = "borderGateIdSetEntity")
    @Mapping(target = "drugPrecursorLists", source = "drugPrecursorLists", qualifiedByName = "drugPrecursorIdSetEntity")
    @Mapping(target = "removeBorderGateList", ignore = true)
    void customPartialUpdate(@MappingTarget License entity, CreateOrUpdateLicenseDto dto);
}
