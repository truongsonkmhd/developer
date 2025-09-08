package vn.gov.moit.service.custom.auth;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Role;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.enumeration.UserTypeEnum;
import vn.gov.moit.repository.RoleRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.security.AuthoritiesConstants;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.security.jwt.MyUserDetail;
import vn.gov.moit.service.custom.ldap.ILdapService;
import vn.gov.moit.service.custom.ldap.bo.LdapUserInfo;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.service.dto.custom.request.auth.AuthenticationRequest;
import org.springframework.stereotype.Service;
import vn.gov.moit.service.dto.custom.request.auth.AuthenticationUser;
import vn.gov.moit.service.dto.custom.response.auth.AuthenticationResponse;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    @Value("${security.jwt.refresh-token-validity-in-seconds}")
    private long RefreshTokenExpirationSeconds;

    @Value("${security.jwt.refresh-token-validity-in-seconds-for-remember-me}")
    private long RefreshTokenExpirationSecondsRememberMe;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final ILdapService ldapService;



    @Transactional
    public AuthenticationResponse authenticate(AuthenticationRequest request){

//        authenticationManager.authenticate(
//            new UsernamePasswordAuthenticationToken(
//                request.getUsername(),
//                request.getPassword()
//            )
//        );

        User user = this.userRepository.getByUserNameAndIsDeletedWithRole(request.getUsername(), false).orElse(null);
        if(user != null && !UserTypeEnum.ADUser.equals(user.getUserType())){       // nếu tìm thấy User và là InternalUser -> kiểm tra password
            if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
                throw new RuntimeException("Sai mật khẩu!");
            }
        }else{      // nếu ko có trong DB hoặc là ko phải InternalUser(là AdUser) -> kiểm tra với LDAP
            LdapUserInfo ldapUserInfo = this.ldapService.getByUsername(request.getUsername());
            if(ldapUserInfo == null)
                throw new UsernameNotFoundException("Sai tên đăng nhập!");
            if(!this.ldapService.authenticationWithAD(request.getUsername(), request.getPassword())){
                throw new RuntimeException("Sai mật khẩu!");
            }

            if(user == null){
                // tránh TH user có isDelete = true (quản trị người dùng xóa trên giao diện)
                user = this.userRepository.getByUserNameLeftJoinRole(request.getUsername()).orElse(null);
                if(user == null){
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
                    user.setRoles(Set.of(role).stream().map(ele ->{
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

        return createAuthenticationResponse(jwtToken, refreshToken, myUserDetail);
    }

    @Transactional
    public AuthenticationResponse loginWithToken(String token){
        String userName = jwtService.extractUsername(token);
        User user = this.userRepository.getByUserNameAndIsDeletedWithRole(userName, false).orElseThrow(() -> new UsernameNotFoundException("User not found!"));
        return createAuthenticationResponse(token, user.getRefreshToken(), new MyUserDetail(user));
    }

    @Transactional
    public AuthenticationResponse refreshToken(String refreshToken){
        User user = this.userRepository.findByRefreshToken(refreshToken).orElseThrow(() -> new RuntimeException("RefreshToken is not valid!"));
        if(!user.getRefreshTokenExpirationTime().isAfter(Instant.now())){
            throw new RuntimeException("RefreshToken is expired!");
        }
        MyUserDetail myUserDetail = new MyUserDetail(user);
        var jwtToken = this.jwtService.generateToken(myUserDetail, false);
        var newRefreshToken = this.jwtService.generateRefreshToken(myUserDetail, false);
        Instant refreshTokenExpirationTime = Instant.now().plusSeconds(RefreshTokenExpirationSeconds);
        user.setRefreshToken(newRefreshToken);
        user.setRefreshTokenExpirationTime(refreshTokenExpirationTime);
        this.userRepository.save(user);

        return createAuthenticationResponse(jwtToken, newRefreshToken, myUserDetail);
    }

    private String generateRefreshToken() {
        try
        {
            byte[] randomNumber = new byte[64];
            SecureRandom random = SecureRandom.getInstanceStrong();
            random.nextBytes(randomNumber);
            return Base64.getEncoder().encodeToString(randomNumber);
        }catch (Exception ex){
            log.error(ex.getMessage(), ex);
            return UUID.randomUUID().toString();
        }
    }

    private AuthenticationResponse createAuthenticationResponse(String token, String refreshToken, MyUserDetail myUserDetail){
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
                .isSupperUser(roleCodeSet.stream().anyMatch(ele -> AuthoritiesConstants.ADMIN_SYSTEM.equals(ele)
                    || AuthoritiesConstants.ADMIN_PROCESS.equals(ele)))
                .build())
            .build();
    }
}
