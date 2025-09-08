package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserGroupDto;
import vn.gov.moit.service.mapper.EntityMapper;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserGroupCustomMapper extends EntityMapper<CreateOrUpdateUserGroupDto, UserGroup> {

    @Mapping(target = "users", source = "users", qualifiedByName = "userIdSet")
    CreateOrUpdateUserGroupDto toDto(UserGroup userGroup);

//    UserGroup toEntity(CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    UserDTO toDtoUserId(User user);

    @Named("userIdSet")
    default Set<UserDTO> toDtoUserIdSet(Set<User> user) {
        return user.stream().map(this::toDtoUserId).collect(Collectors.toSet());
    }

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "users", source = "users", qualifiedByName = "userIdSetEntity")
    UserGroup toEntity(CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto);


    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

    @Named("userIdSetEntity")
    default Set<User> toUserIdSet(Set<UserDTO> userDTOS) {
        return userDTOS.stream().map(this::toUserId).collect(Collectors.toSet());
    }


    @Override
    default void partialUpdate(UserGroup entity, CreateOrUpdateUserGroupDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "users", source = "users", qualifiedByName = "userIdSetEntity")
    void customPartialUpdate(@MappingTarget UserGroup entity, CreateOrUpdateUserGroupDto dto);
}
