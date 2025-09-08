package vn.gov.moit.service.dto.custom.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class AddUserToUserGroupDto {
    @NotNull(message = "Danh sách ID người dùng không được null")
    @NotEmpty(message = "Danh sách ID người dùng không được để trống")
    Set<UUID> UserIds = new HashSet<>();

    @NotNull(message = "Danh sách ID nhóm người dùng không được null")
    @NotEmpty(message = "Danh sách ID nhóm người dùng không được để trống")
    Set<UUID> UserGroupIds = new HashSet<>();
}
