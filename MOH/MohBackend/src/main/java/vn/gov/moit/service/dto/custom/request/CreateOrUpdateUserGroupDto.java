package vn.gov.moit.service.dto.custom.request;

import lombok.*;
import vn.gov.moit.service.dto.UserDTO;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateOrUpdateUserGroupDto {

    private UUID id;

    private String name;

    private String code;

    private Boolean isDeleted = false;

    private Boolean isActivated = true;

    private Set<UserDTO> users = new HashSet<>();
}
