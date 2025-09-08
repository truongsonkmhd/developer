package vn.gov.moit.service.dto.custom.response;

import lombok.*;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.UserDTO;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DocumentWithUsersDTO {
    DocumentDTO documentDTO;

    UserDTO nextUserDTO;

    List<UserDTO> nextUserDTOS;
}
