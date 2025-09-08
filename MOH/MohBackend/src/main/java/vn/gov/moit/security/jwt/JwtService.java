package vn.gov.moit.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vn.gov.moit.domain.User;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jhipster.security.authentication.jwt.base64-secret}")
    private String secretKey;
    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds}")
    private long jwtExpiration;
    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds-for-remember-me}")
    private long jwtExpirationRememberMe;
    @Value("${security.jwt.refresh-token-validity-in-seconds}")
    private long refreshExpiration;
    @Value("${security.jwt.refresh-token-validity-in-seconds-for-remember-me}")
    private long refreshExpirationRememberMe;

    public static final String[] WHITE_LIST_URL = {"/api/v1/auth/**",
        "/v2/api-docs",
        "/v3/api-docs",
        "/v3/api-docs/**",
        "/swagger-resources",
        "/swagger-resources/**",
        "/configuration/ui",
        "/configuration/security",
        "/swagger-ui/**",
        "/webjars/**",
        "/swagger-ui.html",
        "/api/admin-system/users/registry/**",
        "/api/authenticate/**",
        "/api/documents/by-nsw-code/**",
        "api/request-edit-docs/create"
    };

    public static final String CLAIM_USER_ID = "id";
    public static final String CLAIM_USER_FULLNAME = "fullName";

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails, boolean isRememberMe) {
        MyUserDetail myUserDetail = (MyUserDetail) userDetails;
        Map<String, Object> extractClaims = Map.ofEntries(
            Map.entry(CLAIM_USER_ID, myUserDetail.getId()),
            Map.entry(CLAIM_USER_FULLNAME, myUserDetail.getFullName())
        );
        return generateToken(extractClaims, userDetails, isRememberMe);
    }

    public String generateToken(
        Map<String, Object> extraClaims,
        UserDetails userDetails,
        boolean isRememberMe
    ) {
        return buildToken(extraClaims, userDetails, isRememberMe ? jwtExpirationRememberMe : jwtExpiration);
    }

    public String generateRefreshToken(
        UserDetails userDetails,
        boolean isRememberMe
    ) {
        return buildToken(new HashMap<>(), userDetails, isRememberMe ? refreshExpirationRememberMe : refreshExpiration);
    }

    private String buildToken(
        Map<String, Object> extraClaims,
        UserDetails userDetails,
        long expiration
    ) {
        return Jwts
            .builder()
            .setClaims(extraClaims)
            .setSubject(userDetails.getUsername())
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + (expiration * 1000)))
            .signWith(getSignInKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
            .parserBuilder()
            .setSigningKey(getSignInKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     *  hàm lấy thông tin user từ token ra (chỉ lấy các thông tin được thêm vào trong Claim)
     * @return : một vài thông tin được them vào trong Claim của User
     */
    public User getCurrentUser(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        MyUserDetail myUserDetail = (MyUserDetail) authentication.getPrincipal();
        return myUserDetail.convertToUser();
    }

    /**
     * Hàm lấy token hiện tại đang sử dụng
     * @return: token của phiên hiện tại
     */
    public String getCurrentToken() {

        HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(
            RequestContextHolder.getRequestAttributes())).getRequest();

        String AUTHORIZATION_HEADER = "Authorization";
        String header = request.getHeader(AUTHORIZATION_HEADER);

        String BEARER_PREFIX = "Bearer ";
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }

        return Strings.EMPTY;
    }
}
