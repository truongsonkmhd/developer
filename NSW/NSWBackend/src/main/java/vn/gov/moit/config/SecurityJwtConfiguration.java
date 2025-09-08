package vn.gov.moit.config;

import static vn.gov.moit.security.SecurityUtils.AUTHORITIES_KEY;
import static vn.gov.moit.security.SecurityUtils.JWT_ALGORITHM;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import vn.gov.moit.domain.User;
import vn.gov.moit.management.SecurityMetersService;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.security.SpringSecurityAuditorAware;
import vn.gov.moit.security.jwt.MyUserDetail;

@Configuration
@RequiredArgsConstructor
public class SecurityJwtConfiguration {

    private final UserRepository userRepository;

    private final Logger log = LoggerFactory.getLogger(SecurityJwtConfiguration.class);

    @Value("${jhipster.security.authentication.jwt.base64-secret}")
    private String jwtKey;

    @Value("${ad-authentication.ldap.url}")
    private String ldapUrl;

    @Value("${ad-authentication.ldap.user-dn}")
    private String ldapUserDn;

    @Value("${ad-authentication.ldap.user-password}")
    private String ldapUserPassword;

    @Bean
    public JwtDecoder jwtDecoder(SecurityMetersService metersService) {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(getSecretKey()).macAlgorithm(JWT_ALGORITHM).build();
        return token -> {
            try {
                return jwtDecoder.decode(token);
            } catch (Exception e) {
                if (e.getMessage().contains("Invalid signature")) {
                    metersService.trackTokenInvalidSignature();
                } else if (e.getMessage().contains("Jwt expired at")) {
                    metersService.trackTokenExpired();
                } else if (
                    e.getMessage().contains("Invalid JWT serialization") ||
                    e.getMessage().contains("Malformed token") ||
                    e.getMessage().contains("Invalid unsecured/JWS/JWE")
                ) {
                    metersService.trackTokenMalformed();
                } else {
                    log.error("Unknown JWT error {}", e.getMessage());
                }
                throw e;
            }
        };
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(getSecretKey()));
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthorityPrefix("");
        grantedAuthoritiesConverter.setAuthoritiesClaimName(AUTHORITIES_KEY);

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtKey).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, JWT_ALGORITHM.getName());
    }


    @Bean
    public UserDetailsService userDetailsService() {
//        return username -> new MyUserDetail(userRepository.findByUserNameAndIsDeleted(username, false)
//            .orElseThrow(() -> new UsernameNotFoundException("User not found")));
        return  userName -> {
            User user = this.userRepository.getByUserNameAndIsDeletedWithRole(userName, false)
                .orElseThrow(() -> new UsernameNotFoundException("User not found!"));
            return new MyUserDetail(user);
        };
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuditorAware<String> auditorAware() {
        return new SpringSecurityAuditorAware();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ldap
//    @Bean
//    ActiveDirectoryLdapAuthenticationProvider ldapAuthenticationProvider() {
//        return new ActiveDirectoryLdapAuthenticationProvider("2bs.system.vn", "ldap://192.168.100.253:389/");
//    }

    @Bean
    LdapTemplate ldapTemplate(){
        return new LdapTemplate(ldapContextSource());
    }

    @Bean
    LdapContextSource ldapContextSource(){
        LdapContextSource ldapContextSource = new LdapContextSource();
//        ldapContextSource.setUrl("ldap://192.168.100.253:389");
//        ldapContextSource.setUserDn("CN=Administrator,CN=Users,DC=2bs,DC=system,DC=vn");
//        ldapContextSource.setPassword("123456aA@");
        ldapContextSource.setUrl(this.ldapUrl);
        ldapContextSource.setUserDn(this.ldapUserDn);
        ldapContextSource.setPassword(this.ldapUserPassword);
        return ldapContextSource;
    }
}
