package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.UserGroupDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserGroupDto;
import vn.gov.moit.service.dto.custom.request.search.UserGroupSearchDto;
import vn.gov.moit.service.dto.custom.response.UserGroupUpdateResponseDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface IUserGroupCustomService {

    UserGroupDTO createUserGroup(CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto);
    UserGroupUpdateResponseDTO updateUserGroup(CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto);
    List<UserGroupDTO> getAll();
    IResponseMessage search(UserGroupSearchDto userGroupSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAll(UserGroupSearchDto userGroupSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
}
