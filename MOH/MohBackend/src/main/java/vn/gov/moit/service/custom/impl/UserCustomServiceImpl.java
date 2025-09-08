package vn.gov.moit.service.custom.impl;

import com.google.common.base.Strings;
import com.groupdocs.conversion.internal.c.a.s.internal.og.re;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.UserTypeEnum;
import vn.gov.moit.repository.RoleRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.security.AuthoritiesConstants;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IUserCustomService;
import vn.gov.moit.service.custom.ldap.ILdapService;
import vn.gov.moit.service.custom.ldap.bo.LdapUserInfo;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.custom.search.impl.SearchCustomServiceImpl;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.request.AddUserToUserGroupDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserDto;
import vn.gov.moit.service.dto.custom.request.search.UserSearchDto;
import vn.gov.moit.service.dto.custom.response.DocumentProcessingStatusDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.UserMapper;
import vn.gov.moit.service.mapper.custom.UserCustomMapper;
import vn.gov.moit.util.HibernateUtil;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCustomServiceImpl implements IUserCustomService {

    private final Logger LOG = LoggerFactory.getLogger(UserCustomServiceImpl.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final UserCustomMapper userCustomMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final ISearchCustomService searchCustomService;

    private final HibernateUtil hibernateUtil;
    private final EntityManager entityManager;
    private final JwtService jwtService;
    private final ILdapService ldapService;

    @Override
    @Transactional
    public UserDTO customSave(CreateOrUpdateUserDto createOrUpdateUserDto) {
        log.debug("customSave(createOrUpdateUserDto: {}): ", createOrUpdateUserDto);
        User user = this.userCustomMapper.toEntity(createOrUpdateUserDto);

        // chỉ có thể tạo InternalUser
        user.setUserType(UserTypeEnum.InternalUser);

        if(user.getUserName() == null || user.getUserName().isBlank()){
            user.setUserName(user.getEmail());
        }
        user.setPassword(user.getUserName());

        user.setPassword(this.passwordEncoder.encode(user.getPassword()));

        if (this.userRepository.existsByUserName(user.getUserName())) {
            throw new RuntimeException("Tên người dùng đã tồn tại: " + user.getUserName());
        }

        user = this.userRepository.save(user);
        return this.userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserDTO customUpdate(CreateOrUpdateUserDto createOrUpdateUserDto) {
        log.debug("customUpdate(createOrUpdateUserDto: {}): ", createOrUpdateUserDto);

        User currentUser = this.jwtService.getCurrentUser();

        User oldUser = this.userRepository.findById(createOrUpdateUserDto.getId()).orElseThrow();

        User user = this.userCustomMapper.toEntity(createOrUpdateUserDto);
        if(user.getIsDeleted() == null)
            user.setIsDeleted(false);

        // lấy lại thông tin UserType
        user.setUserType(oldUser.getUserType());
        user.setAdUserInfo(oldUser.getAdUserInfo());

        user.setModifiedDate(Instant.now());
        user.setModifiedName(currentUser.getFullName());

        user.setUserName(oldUser.getUserName());
        user.setPassword(oldUser.getPassword());

        // giữ lại danh danh sách userGroup trong DB
        user.setUserGroups(oldUser.getUserGroups().stream().map(ele -> {
            UserGroup userGroup = new UserGroup();
            userGroup.setId(ele.getId());
            return userGroup;
        }).collect(Collectors.toSet()));

        user = this.userRepository.save(user);
        return this.userMapper.toDto(user);
    }

    @Override
    @Transactional
    public boolean addUserToUserGroup(AddUserToUserGroupDto addUserToUserGroupDto) {
        log.debug("addUserToUserGroup(addUserToUserGroupDto: {}): ", addUserToUserGroupDto);

        Set<User> users = this.userRepository.findAllByIdIn(addUserToUserGroupDto.getUserIds());
        Set<UserGroup> userGroups = addUserToUserGroupDto.getUserGroupIds().stream().map(ele -> {
            UserGroup userGroup = new UserGroup();
            userGroup.setId(ele);
            return userGroup;
        }).collect(Collectors.toSet());
        users.forEach(user -> {
            user.setUserGroups(userGroups);
        });
        this.userRepository.saveAll(users);

        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserInfo(UUID id) {
        log.debug("getUserInfo(id: {}): ", id);
        User currentUser = this.jwtService.getCurrentUser();
        if(!currentUser.getId().equals(id)){
            // chỉ cho phép lâý thông tin của User đang đăng nhập
            throw new RuntimeException("Không thể lấy thông tin của người dùng khác!");
        }
        return this.userMapper.toDto(this.userRepository.findById(id).orElseThrow(
            () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
        ));
    }

    @Override
    @Transactional
    public UserDTO updateInfo(CreateOrUpdateUserDto createOrUpdateUserDto) {
        log.debug("updateInfo(createOrUpdateUserDto: {}): ", createOrUpdateUserDto);
        User currentUser = this.jwtService.getCurrentUser();
        if(!currentUser.getId().equals(createOrUpdateUserDto.getId())){
            // chỉ cho phép update thông tin của chính mình (user đang đăng nhập)
            throw new RuntimeException("Không thể thay đổi thông tin của người dùng khác!");
        }

        User user = this.userRepository.findById(createOrUpdateUserDto.getId())
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        // mật khẩu cũ phải giống trong DB thì mới cho đổi
        if(!passwordEncoder.matches(createOrUpdateUserDto.getOldPassword(), user.getPassword())){
            throw new RuntimeException("Sai mật khẩu cũ!");
        }

        // chỉ cho phép sửa các thông tin email, sdt, avatar, password
        user.setEmail(createOrUpdateUserDto.getEmail());
        user.setPhoneNumber(createOrUpdateUserDto.getPhoneNumber());
        user.setAvatar(createOrUpdateUserDto.getAvatar());
        // nếu ko truyền mật khẩu -> lấy mật khẩu cũ
        if(!Strings.isNullOrEmpty(createOrUpdateUserDto.getOldPassword())){
            user.setPassword(this.passwordEncoder.encode(createOrUpdateUserDto.getPassword()));
        }

        // giữ lại danh danh sách userGroup trong DB
        user.setUserGroups(user.getUserGroups().stream().map(ele -> {
            UserGroup userGroup = new UserGroup();
            userGroup.setId(ele.getId());
            return userGroup;
        }).collect(Collectors.toSet()));

        user = this.userRepository.save(user);
        return this.userMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAll() {
        log.debug("getAll(): ");
        return this.userMapper.toDto(this.userRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllNormalUser(Boolean isDeleted) {
        log.debug("getAllNormalUser(isDeleted: {}): ", isDeleted);

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<User> userCriteriaQuery = builder.createQuery(User.class);
        Root<User> userRoot = userCriteriaQuery.from(User.class);

        Role roleNormal = this.roleRepository.findByCode(AuthoritiesConstants.NORMAL_USER).orElseThrow(() ->
            new RuntimeException("Role " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        Predicate predicate = builder.equal(userRoot.get(User_.ROLES).get(Role_.ID), roleNormal.getId());
        if(isDeleted != null)
            predicate = builder.and(predicate, builder.equal(userRoot.get(User_.IS_DELETED), isDeleted));
        userCriteriaQuery.distinct(true);
        return this.userMapper.toDto(this.entityManager.createQuery(userCriteriaQuery.where(predicate)).getResultList());
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(userSearchDto: {}, pageable: {}, explainFields: {}): ", userSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(User.class, userSearchDto,
            false, null, UserDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(userSearchDto: {}, pageable: {}, explainFields: {}): ", userSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(User.class, userSearchDto,
            true, null, UserDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchNormalUser(UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchNormalUser(userSearchDto: {}, pageable: {}, explainFields: {}): ", userSearchDto, pageable, explainFields);
        return this.buildSearchNormalUser(userSearchDto, false, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAllNormalUser(UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAllNormalUser(userSearchDto: {}, pageable: {}, explainFields: {}): ", userSearchDto, pageable, explainFields);
        return this.buildSearchNormalUser(userSearchDto, true, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage documentsBeingProcessedByUser(UUID userId, Pageable pageable){
        log.debug("documentsBeingProcessedByUser(userId: {}, pageable: {}, explainFiel): ", userId, pageable);
        return this.findDocumentsBeingProcessedByUser(userId, pageable);
    }


    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllByUserGroup(UUID userGroupId) {
        log.debug("getAllByUserGroup(userGroupId: {}): ", userGroupId);
        return this.userMapper.toDto(this.userRepository.findAllByUserGroups_Id(userGroupId).stream()
            .sorted((e1, e2) -> e1.getFullName().compareTo(e2.getFullName())).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchByUserGroup(UUID userGroupId, UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchByUserGroup(userGroupId: {}, userSearchDto: {}, pageable: {}, explainFields: {}): ", userGroupId, userSearchDto, pageable, explainFields);
        return this.buildSearchUserByUserGroup(userGroupId, userSearchDto, false, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAllByUserGroup(UUID userGroupId, UserSearchDto userSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAllByUserGroup(userGroupId: {}, userSearchDto: {}, pageable: {}, explainFields: {}): ", userGroupId, userSearchDto, pageable, explainFields);
        return this.buildSearchUserByUserGroup(userGroupId, userSearchDto, true, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage getAllByRole(Pageable pageable) {
        log.debug("getAllByRole(pageable: {}): ", pageable);
        Role role = roleRepository.findByCode(AuthoritiesConstants.NORMAL_USER)
            .orElseThrow(() -> new RuntimeException("Kh�ng c� role code n�y"));


        List<UserDTO> userDTOs = userRepository.findByRoles_Id(role.getId()).stream()
            .map(userMapper::toDto)
            .collect(Collectors.toList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), (long) userDTOs.size(), userDTOs);
    }

    @Override
    @Transactional
    public Boolean syncUserFromAD() {
        log.debug("syncUserFromAD()");
        Instant now = Instant.now();
        User currentUser = this.jwtService.getCurrentUser();
        List<LdapUserInfo> ldapUserInfoList = this.ldapService.getAllUser();
        if(!CollectionUtils.isEmpty(ldapUserInfoList)){
            ldapUserInfoList.forEach(ldapUserInfo -> {
                User user = this.userRepository.getByUserNameLeftJoinRole(ldapUserInfo.getSAMAccountName()).orElse(null);
                if(user == null){
                    user = new User();
                    user.setIsActivated(true);
                    user.setIsDeleted(false);
                    user.setCreatedDate(now);
                    user.setCreatedName(currentUser.getFullName());
                }
                user.setModifiedDate(now);
                user.setUserType(UserTypeEnum.ADUser);
                user.setModifiedName(currentUser.getFullName());
                ldapUserInfo.mapToUser(user);
                this.userRepository.save(user);
            });
        }
        return true;
    }

    // utils \\
    @Transactional(readOnly = true)
    public IResponseMessage buildSearchUserByUserGroup(UUID userGroupId, UserSearchDto userSearchDto, boolean isSearchAll, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("buildSearchUserByUserGroup(userGroupId: {}, userSearchDto: {}, isSearchAll: {}, pageable: {}, explainFields: {}): ",
            userGroupId, userSearchDto, isSearchAll, pageable, explainFields);

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(() -> {
            CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
            Root<User> userCountRoot = countQuery.from(User.class);

            List<Predicate> predicateList = new ArrayList<>();
            predicateList.add(builder.equal(userCountRoot.get(User_.USER_GROUPS).get(UserGroup_.ID), userGroupId));

            List<Predicate> predicateSearch = this.hibernateUtil.buildSearchQuery(userCountRoot, null, User.class, userSearchDto, explainFields);
            if(predicateSearch != null && !predicateSearch.isEmpty()){
                if(isSearchAll){
                    predicateList.add(builder.or(predicateSearch.toArray(new Predicate[predicateSearch.size()])));
                }else{
                    predicateList.addAll(predicateSearch);
                }
            }
            countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
            countQuery.select(builder.count(userCountRoot.get(User_.ID)));

            return this.entityManager.createQuery(countQuery).getSingleResult();
        }, SearchCustomServiceImpl.EXECUTOR);

        CriteriaQuery<User> query = builder.createQuery(User.class);
        Root<User> root = query.from(User.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(builder.equal(root.get(User_.USER_GROUPS).get(UserGroup_.ID), userGroupId));

        List<Predicate> predicateSearch = this.hibernateUtil.buildSearchQuery(root, null, User.class, userSearchDto, explainFields);
        if(predicateSearch != null && !predicateSearch.isEmpty()){
            if(isSearchAll){
                predicateList.add(builder.or(predicateSearch.toArray(new Predicate[predicateSearch.size()])));
            }else{
                predicateList.addAll(predicateSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(root);
        if(pageable.getSort() != null && !pageable.getSort().isEmpty()){
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), root, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if(pageable.getPageSize() > 0){
            finalQuery.setFirstResult((int)pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        List<UserDTO> dataSearch = finalQuery.getResultList().stream().map(ele -> this.userMapper.toDto((User)ele)).toList();
        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }


    @Transactional(readOnly = true)
    public IResponseMessage buildSearchNormalUser(UserSearchDto userSearchDto, boolean isSearchAll, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        UUID normalRoleId = this.roleRepository.findByCode(AuthoritiesConstants.NORMAL_USER)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND))
            .getId();

        Boolean isDeleted;
        if(userSearchDto.getIsDeleted() != null){
            isDeleted = userSearchDto.getIsDeleted();
            userSearchDto.setIsDeleted(null);
        } else {
            isDeleted = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(() -> {
            CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
            Root<User> countUserRoot = countQuery.from(User.class);

            List<Predicate> predicateList = new ArrayList<>();
            predicateList.add(builder.equal(countUserRoot.get(User_.ROLES).get(Role_.ID), normalRoleId));
            if(isDeleted != null){
                predicateList.add(builder.equal(countUserRoot.get(User_.IS_DELETED), isDeleted));
            }


            List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(countUserRoot, null, User.class, userSearchDto, explainFields);
            if(predicatesSearch != null && !predicatesSearch.isEmpty()){
                if(isSearchAll){
                    predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                }else{
                    predicateList.addAll(predicatesSearch);
                }
            }

            countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
            countQuery.select(builder.countDistinct(countUserRoot.get(User_.ID)));
            return this.entityManager.createQuery(countQuery).getSingleResult();
        }, SearchCustomServiceImpl.EXECUTOR);


        CriteriaQuery<User> query = builder.createQuery(User.class);
        Root<User> userRoot = query.from(User.class);
        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(builder.equal(userRoot.get(User_.ROLES).get(Role_.ID), normalRoleId));
        if(isDeleted != null){
            predicateList.add(builder.equal(userRoot.get(User_.IS_DELETED), isDeleted));
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(userRoot, null, User.class, userSearchDto, explainFields);
        if(predicatesSearch != null && !predicatesSearch.isEmpty()){
            if(isSearchAll){
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            }else{
                predicateList.addAll(predicatesSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(userRoot);
        query.distinct(true);
        if(pageable.getSort().isEmpty()){
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), userRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if(pageable.getPageSize() > 0){
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        List<UserDTO> dataSearch = this.userMapper.toDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    @Transactional
    public IResponseMessage findDocumentsBeingProcessedByUser(UUID userId, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<DocumentProcessingStatusDTO> cq = cb.createQuery(DocumentProcessingStatusDTO.class);
        Root<Document> documentRoot = cq.from(Document.class);

        Join<Document, ProcessDoc> processJoin = documentRoot.join(Document_.PROCESS, JoinType.LEFT);
        Join<Document, ProcessDoc> editLicenseProcessJoin = documentRoot.join(Document_.EDIT_LICENSE_PROCESS, JoinType.LEFT);
        Join<Document, ProcessDoc> retrieveLicenseProcessJoin = documentRoot.join(Document_.RETRIEVE_LICENSE_PROCESS, JoinType.LEFT);

        Join<ProcessDoc, StepDoc> stepDocJoin = processJoin.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);
        Join<ProcessDoc, StepDoc> stepDocEditJoin = editLicenseProcessJoin.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);
        Join<ProcessDoc, StepDoc> stepDocRetrieveJoin = retrieveLicenseProcessJoin.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);

        Join<StepDoc, User> userInStepDocJoin = stepDocJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
        Join<StepDoc, User> userInStepDocEditJoin = stepDocEditJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
        Join<StepDoc, User> userInStepDocRetrieveJoin = stepDocRetrieveJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);

        Predicate isProcessingPredicate = cb.or(
            cb.isTrue(stepDocJoin.get(StepDoc_.IS_PROCESSING)),
            cb.isTrue(stepDocEditJoin.get(StepDoc_.IS_PROCESSING)),
            cb.isTrue(stepDocRetrieveJoin.get(StepDoc_.IS_PROCESSING))
        );

        Predicate userPredicate = cb.or(
            cb.equal(userInStepDocJoin.get(User_.ID), userId),
            cb.equal(userInStepDocEditJoin.get(User_.ID), userId),
            cb.equal(userInStepDocRetrieveJoin.get(User_.ID), userId)
        );

        cq.select(cb.construct(
            DocumentProcessingStatusDTO.class,
            documentRoot,
            processJoin,
            stepDocJoin
        )).where(
            cb.and(isProcessingPredicate, userPredicate)
        );

        TypedQuery<DocumentProcessingStatusDTO> query = entityManager.createQuery(cq);
        query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
        query.setMaxResults(pageable.getPageSize());
        List<DocumentProcessingStatusDTO> results = query.getResultList();

        // Tạo truy vấn để đếm tổng số bản ghi
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Document> countRoot = countQuery.from(Document.class);

        Join<Document, ProcessDoc> countProcessJoin = countRoot.join(Document_.PROCESS, JoinType.LEFT);
        Join<Document, ProcessDoc> countEditLicenseProcessJoin = countRoot.join(Document_.EDIT_LICENSE_PROCESS, JoinType.LEFT);
        Join<Document, ProcessDoc> countRetrieveLicenseProcessJoin = countRoot.join(Document_.RETRIEVE_LICENSE_PROCESS, JoinType.LEFT);

        Join<ProcessDoc, StepDoc> countStepDocJoin = countProcessJoin.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);
        Join<ProcessDoc, StepDoc> countStepDocEditJoin = countEditLicenseProcessJoin.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);
        Join<ProcessDoc, StepDoc> countStepDocRetrieveJoin = countRetrieveLicenseProcessJoin.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);

        Join<StepDoc, User> countUserInStepDocJoin = countStepDocJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
        Join<StepDoc, User> countUserInStepDocEditJoin = countStepDocEditJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
        Join<StepDoc, User> countUserInStepDocRetrieveJoin = countStepDocRetrieveJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
        Predicate isProcessingPredicateCount = cb.or(
            cb.isTrue(countStepDocJoin.get(StepDoc_.IS_PROCESSING)),
            cb.isTrue(countStepDocEditJoin.get(StepDoc_.IS_PROCESSING)),
            cb.isTrue(countStepDocRetrieveJoin.get(StepDoc_.IS_PROCESSING))
        );

        Predicate userPredicateCount = cb.or(
            cb.equal(countUserInStepDocJoin.get(User_.ID), userId),
            cb.equal(countUserInStepDocEditJoin.get(User_.ID), userId),
            cb.equal(countUserInStepDocRetrieveJoin.get(User_.ID), userId)
        );

        countQuery.select(cb.count(countRoot)).where(
            cb.and(isProcessingPredicateCount, userPredicateCount)
        );

        Long totalRecords = entityManager.createQuery(countQuery).getSingleResult();

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), totalRecords, results);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> allUserByRoleNormalUser() {
        Role role = roleRepository.findByCode(AuthoritiesConstants.NORMAL_USER)
            .orElseThrow(() -> new RuntimeException("Không có role code này"));


        return userRepository.findByRoles_Id(role.getId()).stream()
            .map(userMapper::toDto)
            .collect(Collectors.toList());

    }

}

