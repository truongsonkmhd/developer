package vn.gov.moit.util;

import vn.gov.moit.domain.User;
import vn.gov.moit.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Slf4j
public class TokenUtil {


    @Value("${jhipster.security.authentication.jwt.base64-secret}")
    private String base64_secret;
    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds}")
    private long token_validity_in_seconds;
    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds-for-remember-me}")
    private long token_validity_in_seconds_for_remember_me;

    private final UserRepository userRepository;

    public TokenUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private final String CLAIM_USERID = "UserId";
    private final String CLAIM_ROLE = "Roles";

    public String generateToken(User user, boolean isRememberMe) throws JOSEException {
        if(user == null) throw new RuntimeException("generateToken(): user must not be null!");
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
            .issuer("DuowngTora")
            .subject(user.getUserName())
            .issueTime(new Date(Instant.now().toEpochMilli()))
            .expirationTime(new Date(Instant.now().plus(isRememberMe ? token_validity_in_seconds_for_remember_me: token_validity_in_seconds, ChronoUnit.SECONDS).toEpochMilli()))
            .claim(CLAIM_USERID, user.getId())
            .claim(CLAIM_ROLE, user.getRoles().stream().map(ele -> ele.getCode()).collect(Collectors.joining(", ")))
            .build();

        Payload payload = new Payload(claimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(jwsHeader, payload);

        jwsObject.sign(new MACSigner(base64_secret.getBytes()));
        return jwsObject.serialize();
    }

    public boolean validateToken(String token) throws JOSEException, ParseException {
        if(token == null || token.isBlank()) return false;
        JWSVerifier jwsVerifier = new MACVerifier(base64_secret.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);
        boolean isValid = signedJWT.verify(jwsVerifier);

        if(!isValid){
            throw new RuntimeException("token is not valid!");
        }

        if(signedJWT.getJWTClaimsSet().getExpirationTime().before(new Date(Instant.now().toEpochMilli()))){
            throw new RuntimeException("token is Expired!");
        }


        return isValid;
    }


    /**
     *  hàm lấy thông tin user từ token ra (chỉ lấy các thông tin được thêm vào trong Claim)
     * @return : một vài thông tin được them vào trong Claim của User
     */
    public User getClaimsInfoCurrentUser(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var jwt = (Jwt)authentication.getPrincipal();
        User user = new User();
        user.setId(jwt.getClaim(CLAIM_USERID));
        user.setUserName(jwt.getSubject());
        return user;
    }


    /**
     *  hàm lầy full thông tin user từ DB
     * @return: full thông tin user từ DB
     */
    public User getCurrentUser(){
        try
        {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            var jwt = (Jwt)authentication.getPrincipal();
            return this.userRepository.findById(jwt.getClaim(CLAIM_USERID)).orElse(null);
        }catch (Exception ex){
            log.error(ex.getMessage(), ex);
            return null;
        }
    }
}
