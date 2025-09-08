package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.*;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.service.dto.ProcessDocDTO;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserGroupDTO;

/**
 * Mapper for the entity {@link StepDoc} and its DTO {@link StepDocDTO}.
 */
@Mapper(componentModel = "spring")
public interface StepDocMapper extends EntityMapper<StepDocDTO, StepDoc> {
    @Mapping(target = "defaultUser", source = "defaultUser", qualifiedByName = "userId")
    @Mapping(target = "userGroup", source = "userGroup", qualifiedByName = "userGroupId")
    @Mapping(target = "processDoc", source = "processDoc", qualifiedByName = "processDocId")
    @Mapping(target = "userInStepDocs", source = "userInStepDocs", qualifiedByName = "userIdSet")
//    @Mapping(target = "isApprove", source = "isApprove")
    StepDocDTO toDto(StepDoc s);

//    @Mapping(target = "removeUserInStepDocs", ignore = true)
//    StepDoc toEntity(StepDocDTO stepDocDTO);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    UserDTO toDtoUserId(User user);

    @Named("userIdSet")
    default Set<UserDTO> toDtoUserIdSet(Set<User> user) {
        return user.stream().map(this::toDtoUserId).collect(Collectors.toSet());
    }

    @Named("userGroupId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserGroupDTO toDtoUserGroupId(UserGroup userGroup);

    @Named("processDocId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDocDTO toDtoProcessDocId(ProcessDoc processDoc);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "defaultUser", source = "defaultUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "userGroup", source = "userGroup", qualifiedByName = "userGroupIdEntity")
    @Mapping(target = "processDoc", source = "processDoc", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "removeUserInStepDocs", ignore = true)
    StepDoc toEntity(StepDocDTO stepDocDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("userIdSetEntity")
    default Set<User> toUserIdSet(Set<UserDTO> userDTOS) {
        return userDTOS.stream().map(this::toUserId).collect(Collectors.toSet());
    }

    @Named("userGroupIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserGroup toUserGroupId(UserGroupDTO userGroupDTO);

    @Named("processDocIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProcessDoc toProcessDocId(ProcessDocDTO processDocDTO);


    @Override
    default void partialUpdate(StepDoc entity, StepDocDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "defaultUser", source = "defaultUser", qualifiedByName = "userIdEntity")
    @Mapping(target = "userGroup", source = "userGroup", qualifiedByName = "userGroupIdEntity")
    @Mapping(target = "processDoc", source = "processDoc", qualifiedByName = "processDocIdEntity")
    @Mapping(target = "removeUserInStepDocs", ignore = true)
    void customPartialUpdate(@MappingTarget StepDoc entity, StepDocDTO dto);
}
