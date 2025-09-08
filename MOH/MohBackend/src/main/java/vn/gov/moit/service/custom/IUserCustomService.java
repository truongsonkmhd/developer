package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.request.AddUserToUserGroupDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserDto;
import vn.gov.moit.service.dto.custom.request.search.UserSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface IUserCustomService {

    UserDTO customSave(CreateOrUpdateUserDto createOrUpdateUserDto);
    UserDTO customUpdate(CreateOrUpdateUserDto createOrUpdateUserDto);
    boolean addUserToUserGroup(AddUserToUserGroupDto addUserToUserGroupDto);
    UserDTO getUserInfo(UUID id);
    UserDTO updateInfo(CreateOrUpdateUserDto createOrUpdateUserDto);
    List<UserDTO> getAll();
    List<UserDTO> getAllNormalUser(Boolean isDeleted);
    IResponseMessage search(UserSearchDto userSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAll(UserSearchDto userSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchNormalUser(UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllNormalUser(UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage documentsBeingProcessedByUser(UUID userId, Pageable pageable);
    List<UserDTO> getAllByUserGroup(UUID userGroupId);
    IResponseMessage searchByUserGroup(UUID userGroupId, UserSearchDto userSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllByUserGroup(UUID userGroupId, UserSearchDto userSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage getAllByRole(Pageable pageable);

    List<UserDTO> allUserByRoleNormalUser();

    // đồng bộ dữ liệu User từ AD
    Boolean syncUserFromAD();
}
