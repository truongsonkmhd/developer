package vn.gov.moit.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.StepInProcess;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.repository.UserGroupRepository;
import vn.gov.moit.service.UserGroupService;
import vn.gov.moit.service.dto.UserGroupDTO;
import vn.gov.moit.service.mapper.UserGroupMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.UserGroup}.
 */
@Service
@Transactional
public class UserGroupServiceImpl implements UserGroupService {

    private final Logger log = LoggerFactory.getLogger(UserGroupServiceImpl.class);

    private final UserGroupRepository userGroupRepository;
    private final StepInProcessRepository stepInProcessRepository;

    private final UserGroupMapper userGroupMapper;

    public UserGroupServiceImpl(UserGroupRepository userGroupRepository, StepInProcessRepository stepInProcessRepository, UserGroupMapper userGroupMapper) {
        this.userGroupRepository = userGroupRepository;
        this.stepInProcessRepository = stepInProcessRepository;
        this.userGroupMapper = userGroupMapper;
    }

    @Override
    public UserGroupDTO save(UserGroupDTO userGroupDTO) {
        log.debug("Request to save UserGroup : {}", userGroupDTO);
        UserGroup userGroup = userGroupMapper.toEntity(userGroupDTO);
        userGroup = userGroupRepository.save(userGroup);
        return userGroupMapper.toDto(userGroup);
    }

    @Override
    public UserGroupDTO update(UserGroupDTO userGroupDTO) {
        log.debug("Request to update UserGroup : {}", userGroupDTO);
        UserGroup userGroup = userGroupMapper.toEntity(userGroupDTO);
        userGroup = userGroupRepository.save(userGroup);
        return userGroupMapper.toDto(userGroup);
    }

    @Override
    public Optional<UserGroupDTO> partialUpdate(UserGroupDTO userGroupDTO) {
        log.debug("Request to partially update UserGroup : {}", userGroupDTO);

        return userGroupRepository
            .findById(userGroupDTO.getId())
            .map(existingUserGroup -> {
                userGroupMapper.partialUpdate(existingUserGroup, userGroupDTO);

                return existingUserGroup;
            })
            .map(userGroupRepository::save)
            .map(userGroupMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserGroupDTO> findAll(Pageable pageable) {
        log.debug("Request to get all UserGroups");
        return userGroupRepository.findAll(pageable).map(userGroupMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserGroupDTO> findOne(UUID id) {
        log.debug("Request to get UserGroup : {}", id);
        return userGroupRepository.findById(id).map(userGroupMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete UserGroup : {}", id);

        if (isUserGroupInStep(id)) {
            throw new RuntimeException("Không thể xóa nhóm người dùng vì nó được tham gia trong các bước trong quá trình.");
        }

        userGroupRepository.deleteRelJhiUserUserGroupByUserGroup(id);

        userGroupRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean isUserGroupInStep(UUID userGroupId) {
        List<StepInProcess> steps = stepInProcessRepository.findByUserGroup_Id(userGroupId);
        return !steps.isEmpty();
    }
}
