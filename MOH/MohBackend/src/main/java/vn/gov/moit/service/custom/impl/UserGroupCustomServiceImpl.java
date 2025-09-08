package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.StepInProcess;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserGroup;
import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.repository.UserGroupRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IUserGroupCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserGroupDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserGroupDto;
import vn.gov.moit.service.dto.custom.request.search.UserGroupSearchDto;
import vn.gov.moit.service.dto.custom.response.StepInProcessDetailDTO;
import vn.gov.moit.service.dto.custom.response.UserGroupUpdateResponseDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.mapper.ProcessMapper;
import vn.gov.moit.service.mapper.StepInProcessMapper;
import vn.gov.moit.service.mapper.UserGroupMapper;
import vn.gov.moit.service.mapper.custom.UserGroupCustomMapper;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class UserGroupCustomServiceImpl implements IUserGroupCustomService {

    UserGroupRepository userGroupRepository;
    UserRepository userRepository;
    StepInProcessRepository stepInProcessRepository;

    UserGroupMapper userGroupMapper;
    UserGroupCustomMapper userGroupCustomMapper;
    ProcessMapper processMapper;
    StepInProcessMapper stepInProcessMapper;

    JwtService jwtService;
    ISearchCustomService searchCustomService;

    @Override
    @Transactional
    public UserGroupDTO createUserGroup(CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto) {
        log.debug("createUserGroup(createOrUpdateUserGroupDto: {}): ", createOrUpdateUserGroupDto);

        User currentUser = this.jwtService.getCurrentUser();
        Instant now = Instant.now();

        UserGroup userGroup = this.userGroupCustomMapper.toEntity(createOrUpdateUserGroupDto);
        userGroup.setCreated(currentUser);
        userGroup.setCreatedName(currentUser.getFullName());
        userGroup.setCreatedDate(now);
        userGroup.setModified(currentUser);
        userGroup.setModifiedName(currentUser.getFullName());
        userGroup.setModifiedDate(now);

        userGroup = this.userGroupRepository.save(userGroup);

        // thêm user vào userGroup
        if (createOrUpdateUserGroupDto.getUsers() != null && !createOrUpdateUserGroupDto.getUsers().isEmpty()) {
            Set<User> users = this.userRepository.findAllByIdIn(createOrUpdateUserGroupDto.getUsers()
                .stream().map(ele -> ele.getId()).collect(Collectors.toSet()));
            for (User user : users) {
                user.addUserGroups(userGroup);
            }
            this.userRepository.saveAll(users);
        }
        return this.userGroupMapper.toDto(userGroup);
    }

    @Override
    @Transactional
    public UserGroupUpdateResponseDTO updateUserGroup(CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto) {
        log.debug("updateUserGroup(createOrUpdateUserGroupDto: {}): ", createOrUpdateUserGroupDto);

        User currentUser = this.jwtService.getCurrentUser();
        Instant now = Instant.now();
        UserGroup userGroupOld = this.userGroupRepository.findById(createOrUpdateUserGroupDto.getId()).orElseThrow();

        // Lấy danh sách ID của người dùng mới từ dto
        Set<UUID> newUserIds = createOrUpdateUserGroupDto.getUsers() != null ?
            createOrUpdateUserGroupDto.getUsers().stream()
                .map(UserDTO::getId)
                .collect(Collectors.toSet()) :
            new HashSet<>();

        // Tìm tất cả người dùng mới từ cơ sở dữ liệu dựa trên ID
        Set<User> newUsers = this.userRepository.findAllByIdIn(newUserIds);

        // Lấy danh sách người dùng cũ
        Set<User> currentUsers = userGroupOld.getUsers();

        // Xác định người dùng cần xóa
        Set<User> usersToRemove = currentUsers.stream()
            .filter(user -> !newUserIds.contains(user.getId()))
            .collect(Collectors.toSet());

        // Giữ lại người dùng là defaultUser trong StepInProcess
        Set<User> usersToKeep = usersToRemove.stream()
            .filter(user -> isUserDefaultInStep(user.getId(), userGroupOld))
            .collect(Collectors.toSet());

        // Xóa tất cả user cũ, sau đó thêm lại những user cần giữ
        if (!usersToRemove.isEmpty()) {
            // Tiến hành xóa người dùng
            for (User user : usersToRemove) {
                if (!usersToKeep.contains(user)) {
                    user.removeUserGroups(userGroupOld);
                }
            }
            this.userRepository.saveAll(usersToRemove);
        }

        // Cập nhật UserGroup mới
        UserGroup userGroup = this.userGroupCustomMapper.toEntity(createOrUpdateUserGroupDto);
        userGroup.setCreated(userGroupOld.getCreated());
        userGroup.setCreatedName(currentUser.getCreatedName());
        userGroup.setCreatedDate(currentUser.getCreatedDate());
        userGroup.setModified(currentUser);
        userGroup.setModifiedName(currentUser.getFullName());
        userGroup.setModifiedDate(now);
        userGroup = this.userGroupRepository.save(userGroup);

        // Thêm user mới vào userGroup
        if (!newUsers.isEmpty()) {
            for (User user : newUsers) {
                user.addUserGroups(userGroup);
            }
            this.userRepository.saveAll(newUsers);
        }

        // Lấy tên người dùng cần giữ lại
        List<String> defaultUserNames = usersToKeep.stream()
            .map(User::getFullName)
            .collect(Collectors.toList());

        // Lấy chi tiết về defaultUser
        Map<String, List<StepInProcessDetailDTO>> defaultUserDetails = new HashMap<>();
        for (User user : usersToKeep) {
            String userName = user.getFullName();
            List<StepInProcessDetailDTO> processAndStepDetails = stepInProcessRepository.findByDefaultUserIdAndUserGroup_Id(user.getId(), userGroupOld.getId()).stream()
                .map(step -> new StepInProcessDetailDTO(this.processMapper.toDto(step.getProcess()), this.stepInProcessMapper.toDto(step)))
                .collect(Collectors.toList());
            defaultUserDetails.put(userName, processAndStepDetails);
        }

        List<User> allUsers = new ArrayList<>();
        allUsers.addAll(usersToKeep);
        allUsers.addAll(newUsers);

        return new UserGroupUpdateResponseDTO(this.userGroupMapper.toDto(userGroup), defaultUserNames, defaultUserDetails, allUsers);
    }


    @Override
    @Transactional(readOnly = true)
    public List<UserGroupDTO> getAll() {
        log.debug("getAll(): ");
        return this.userGroupMapper.toDto(this.userGroupRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(UserGroupSearchDto userGroupSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(userGroupSearchDto: {}, pageable: {}, explainFields: {}): ", userGroupSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(UserGroup.class, userGroupSearchDto,
            false, null, UserGroupDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(UserGroupSearchDto userGroupSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAll(userGroupSearchDto: {}, pageable: {}, explainFields: {}): ", userGroupSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(UserGroup.class, userGroupSearchDto,
            true, null, UserGroupDTO.class, pageable, explainFields);
    }

    @Transactional(readOnly = true)
    public boolean isUserDefaultInStep(UUID userId, UserGroup userGroup) {
        List<StepInProcess> steps = stepInProcessRepository.findByDefaultUserIdAndUserGroup_Id(userId, userGroup.getId());
        return !steps.isEmpty();
    }

}
