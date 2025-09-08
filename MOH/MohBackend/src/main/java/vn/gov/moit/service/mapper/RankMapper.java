package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Rank;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Rank} and its DTO {@link RankDTO}.
 */
@Mapper(componentModel = "spring")
public interface RankMapper extends EntityMapper<RankDTO, Rank> {
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    RankDTO toDto(Rank s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // duowngtora \\

    @Mapping(target = "created", source = "created", qualifiedByName = "userEntityId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userEntityId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userEntityId")
    Rank toEntity(RankDTO dto);

    @Named("userEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toEntityUserId(UserDTO dto);

    @Override
    default void partialUpdate(Rank entity, RankDTO dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "created", source = "created", qualifiedByName = "userEntityId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userEntityId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userEntityId")
    void customPartialUpdate(@MappingTarget Rank entity, RankDTO dto);
}
