package vn.gov.moit.service.custom.auth;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.EidBytBackendConstant;
import vn.gov.moit.domain.Role;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.enumeration.UserTypeEnum;
import vn.gov.moit.p07.Byt07BackendConstant;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.RoleRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.security.AuthoritiesConstants;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.security.jwt.MyUserDetail;
import vn.gov.moit.service.custom.ldap.ILdapService;
import vn.gov.moit.service.custom.ldap.bo.LdapUserInfo;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.service.dto.custom.request.auth.AccessTokenBytRequest;
import vn.gov.moit.service.dto.custom.request.auth.AuthenticationRequest;
import org.springframework.stereotype.Service;
import vn.gov.moit.service.dto.custom.request.auth.AuthenticationUser;
import vn.gov.moit.service.dto.custom.response.auth.AccessTokenBytResponse;
import vn.gov.moit.service.dto.custom.response.auth.AuthenticationEidResponse;
import vn.gov.moit.service.dto.custom.response.auth.AuthenticationResponse;
import vn.gov.moit.service.dto.custom.response.auth.UserBytResponse;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
import vn.gov.moit.service.mapper.ProvinceMapper;
import vn.gov.moit.service.mapper.WardMapper;
import vn.gov.moit.util.CacheUtil;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.DateTimeUtil;
import vn.gov.moit.util.customCache.CustomCache;

import java.security.SecureRandom;
import java.text.MessageFormat;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final WardMapper wardMapper;
    private final ProvinceMapper provinceMapper;
    @Value("${security.jwt.refresh-token-validity-in-seconds}")
    private long RefreshTokenExpirationSeconds;

    @Value("${security.jwt.refresh-token-validity-in-seconds-for-remember-me}")
    private long RefreshTokenExpirationSecondsRememberMe;

    @Value("${eid-dvc-byt.base-url}")
    public String eid_byt_url;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final ILdapService ldapService;
    private final CallApiUtil callApiUtil;
    private final CacheManager cacheManager;
    private final CustomCache<String, UserBytResponse> bytUserCustomCache;


    private static final String USER_EID_CACHE = "All_User_Eid";


    private static ObjectMapper OBJECTMAPPER = new ObjectMapper();

    static {
        OBJECTMAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        OBJECTMAPPER.registerModule(new JSR310Module());
    }

    @Transactional
    public AuthenticationResponse authenticate(AuthenticationRequest request) {

//        authenticationManager.authenticate(
//            new UsernamePasswordAuthenticationToken(
//                request.getUsername(),
//                request.getPassword()
//            )
//        );

        User user = this.userRepository.getByUserNameAndIsDeletedWithRole(request.getUsername(), false).orElse(null);
        if (user != null && !UserTypeEnum.ADUser.equals(user.getUserType())) {       // nếu tìm thấy User và là InternalUser -> kiểm tra password
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new RuntimeException("Sai mật khẩu!");
            }
        } else {      // nếu ko có trong DB hoặc là ko phải InternalUser(là AdUser) -> kiểm tra với LDAP
            LdapUserInfo ldapUserInfo = this.ldapService.getByUsername(request.getUsername());
            if (ldapUserInfo == null)
                throw new UsernameNotFoundException("Sai tên đăng nhập!");
            if (!this.ldapService.authenticationWithAD(request.getUsername(), request.getPassword())) {
                throw new RuntimeException("Sai mật khẩu!");
            }

            if (user == null) {
                // tránh TH user có isDelete = true (quản trị người dùng xóa trên giao diện)
                user = this.userRepository.getByUserNameLeftJoinRole(request.getUsername()).orElse(null);
                if (user == null) {
                    Instant now = Instant.now();
                    user = new User();
                    user.setUserType(UserTypeEnum.ADUser);
                    user.setIsActivated(true);
                    user.setIsDeleted(false);
                    user.setCreatedName(UserTypeEnum.ADUser.getValue());
                    user.setCreatedDate(now);
                    user.setModifiedName(UserTypeEnum.ADUser.getValue());
                    user.setModifiedDate(now);
                    Role role = this.roleRepository.findByCode(AuthoritiesConstants.NORMAL_USER)
                        .orElseThrow(() -> new RuntimeException("Role NORMAL_USER " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                    user.setRoles(Set.of(role).stream().map(ele -> {
                        Role roleTemp = new Role();
                        roleTemp.setId(ele.getId());
                        roleTemp.setCode(ele.getCode());
                        return roleTemp;
                    }).collect(Collectors.toSet()));
                    this.userRepository.save(user);
                }
            }

            try {
                user.setAdUserInfo(WebServiceImpl.objectMapper.writeValueAsString(ldapUserInfo));
            } catch (JsonProcessingException ex) {
                log.error(ex.getMessage(), ex);
            }
            user.setUserName(ldapUserInfo.getSAMAccountName());
            user.setEmail(ldapUserInfo.getEmail());
            user.setFullName(ldapUserInfo.getFullName());
        }

        MyUserDetail myUserDetail = new MyUserDetail(user);
        var jwtToken = this.jwtService.generateToken(myUserDetail, request.getIsRememberMe());
        var refreshToken = jwtService.generateRefreshToken(myUserDetail, request.getIsRememberMe());
        Instant refreshTokenExpirationTime = Instant.now().plusSeconds(request.getIsRememberMe() ? RefreshTokenExpirationSecondsRememberMe : RefreshTokenExpirationSeconds);
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpirationTime(refreshTokenExpirationTime);
        this.userRepository.save(user);

        return createAuthenticationResponse(jwtToken, refreshToken, myUserDetail, user);
    }

    @Transactional
    public AuthenticationResponse loginWithToken(String token) {
        String userName = jwtService.extractUsername(token);
        User user = this.userRepository.getByUserNameAndIsDeletedWithRole(userName, false).orElseThrow(() -> new UsernameNotFoundException("User not found!"));
        return createAuthenticationResponse(token, user.getRefreshToken(), new MyUserDetail(user), user);
    }

    @Transactional
    public AuthenticationResponse refreshToken(String refreshToken) {
        User user = this.userRepository.findByRefreshToken(refreshToken).orElseThrow(() -> new RuntimeException("RefreshToken is not valid!"));
        if (!user.getRefreshTokenExpirationTime().isAfter(Instant.now())) {
            throw new RuntimeException("RefreshToken is expired!");
        }
        MyUserDetail myUserDetail = new MyUserDetail(user);
        var jwtToken = this.jwtService.generateToken(myUserDetail, false);
        var newRefreshToken = this.jwtService.generateRefreshToken(myUserDetail, false);
        Instant refreshTokenExpirationTime = Instant.now().plusSeconds(RefreshTokenExpirationSeconds);
        user.setRefreshToken(newRefreshToken);
        user.setRefreshTokenExpirationTime(refreshTokenExpirationTime);
        this.userRepository.save(user);

        return createAuthenticationResponse(jwtToken, newRefreshToken, myUserDetail, user);
    }

    private String generateRefreshToken() {
        try {
            byte[] randomNumber = new byte[64];
            SecureRandom random = SecureRandom.getInstanceStrong();
            random.nextBytes(randomNumber);
            return Base64.getEncoder().encodeToString(randomNumber);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return UUID.randomUUID().toString();
        }
    }

    private AuthenticationResponse createAuthenticationResponse(String token, String refreshToken, MyUserDetail myUserDetail, User user) {
        Set<String> roleCodeSet = myUserDetail.getRoles().stream().map(Role::getCode).collect(Collectors.toSet());
        return AuthenticationResponse.builder()
            .isAuthenticated(true)
            .token(token)
            .refreshToken(refreshToken)
            .user(AuthenticationUser.builder()
                .id(myUserDetail.getId())
                .avatar(myUserDetail.getAvatar())
                .email(myUserDetail.getEmail())
                .name(myUserDetail.getFullName())
                .roles(roleCodeSet)
                .companyAddress(user.getCompanyAddress())
                .companyCode(user.getCompanyCode())
                .companyEmail(user.getCompanyEmail())
                .companyFax(user.getCompanyFax())
                .companyName(user.getCompanyName())
                .ward(wardMapper.toDto(user.getWard()))
                .province(provinceMapper.toDto(user.getProvince()))
                .isSupperUser(roleCodeSet.stream().anyMatch(ele -> AuthoritiesConstants.ADMIN_SYSTEM.equals(ele)
                    || AuthoritiesConstants.ADMIN_PROCESS.equals(ele)))
                .build())
            .build();
    }

    public AuthenticationEidResponse authenticateEId(String authorizationCode) {
        AccessTokenBytResponse tokenResponse = fetchAccessToken(authorizationCode);

        UserBytResponse userResponse = fetchUserInfo(tokenResponse.getAccess_token());

        bytUserCustomCache.put(tokenResponse.getAccess_token(), userResponse, Long.valueOf(tokenResponse.getExpires_in()) * 1000);       // tính theo S nên cần * 1000
        User user = userRepository.getByUserNameAndIsDeletedWithRole(userResponse.getUsername(), false).orElse(new User());
        user.userName(userResponse.getUsername())
            .fullName(userResponse.getTen())
            .email(userResponse.getEmail())
            .phoneNumber(userResponse.getDienthoai())
            .userType(UserTypeEnum.EIDUser)
            .isDeleted(false)
            .isActivated(true)
            .roles(Set.of(this.roleRepository.findByCode(AuthoritiesConstants.NORMAL_USER)
                .orElseThrow(() -> new RuntimeException("Role " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND))));

        this.userRepository.save(user);

        return buildAuthenticationResponse(tokenResponse, userResponse);
    }

    /**
     * Gọi API để lấy Access Token từ EID
     */
    public AccessTokenBytResponse fetchAccessToken(String authorizationCode) {
        AccessTokenBytRequest request = AccessTokenBytRequest.builder()
            .client_id(EidBytBackendConstant.client_id)
            .grant_type(EidBytBackendConstant.grant_type)
            .client_secret(EidBytBackendConstant.client_secret)
            .redirect_uri(EidBytBackendConstant.redirect_uri)
            .code(authorizationCode)
            .build();

        Map<String, Object> formData = new HashMap<>();
        formData.put(AccessTokenBytRequest.Fields.grant_type, request.getGrant_type());
        formData.put(AccessTokenBytRequest.Fields.client_id, request.getClient_id());
        formData.put(AccessTokenBytRequest.Fields.client_secret, request.getClient_secret());
        formData.put(AccessTokenBytRequest.Fields.redirect_uri, request.getRedirect_uri());
        formData.put(AccessTokenBytRequest.Fields.code, request.getCode());

        try {
            return postOneDtoEID(EidBytBackendConstant.API_GET_ACCESS_TOKEN, HttpMethod.POST, formData, null);
        } catch (Exception ex) {
            log.error("Error fetching access token from EID", ex);
            throw new RuntimeException("Failed to get access token from EID", ex);
        }
    }

    /**
     * Gọi API để lấy thông tin người dùng từ EID
     */
    public UserBytResponse fetchUserInfo(String accessToken) {
        String apiUrl = eid_byt_url + EidBytBackendConstant.API_GET_USER;
        try {
            return callApiUtil.createRestTemplateFormData(apiUrl, HttpMethod.GET, null, accessToken, UserBytResponse.class);
        } catch (Exception ex) {
            log.error("Error fetching user info from EID", ex);
            throw new RuntimeException("Failed to get user info from EID", ex);
        }
    }

    /**
     * Build kết quả trả về
     */
    public AuthenticationEidResponse buildAuthenticationResponse(AccessTokenBytResponse tokenRes,
                                                                 UserBytResponse userRes) {
        return AuthenticationEidResponse.builder()
            .isAuthenticated(true)
            .token(tokenRes.getAccess_token())
            .refreshToken(tokenRes.getRefresh_token())
            .user(userRes)
            .build();
    }

    public AccessTokenBytResponse postOneDtoEID(String url, HttpMethod method, Map<String, Object> requestParams, Object... params) throws Exception {
        StringBuilder builder = new StringBuilder();
        builder.append(eid_byt_url);
        builder.append(url);
        AccessTokenBytResponse response = this.callApiUtil.createRestTemplateFormDataEID(createURL(builder.toString(), params), method, requestParams, AccessTokenBytResponse.class);
        return response;
    }

    private String createURL(String restURL, Object... params) {
        return new MessageFormat(restURL).format(params);
    }

}
