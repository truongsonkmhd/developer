package vn.gov.moit.service.dto.custom.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.UserGroupDTO;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserGroupUpdateResponseDTO {

    private UserGroupDTO userGroupDTO;
    private List<String> defaultUserNames;
    private Map<String, List<StepInProcessDetailDTO>> defaultUserDetails;
    List<User> allUsers;
}
