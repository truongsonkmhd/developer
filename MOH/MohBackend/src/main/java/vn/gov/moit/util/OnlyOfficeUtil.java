package vn.gov.moit.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

@Component
public class OnlyOfficeUtil {

    @Value("${only-office.secret-key:}")
    private String onlyOfficeSecretKey;

    @Value("${only-office.expiration-seconds:3600}")
    private Long onlyOfficeExpiration;

    public String generateToken(Map<String, Object> claims) {
        long currentTimeMillis = System.currentTimeMillis();
        return Jwts
            .builder()
            .setClaims(claims)
            .setSubject("Only Office")
            .setIssuedAt(new Date(currentTimeMillis))
            .setExpiration(new Date(currentTimeMillis + (onlyOfficeExpiration * 1000)))
            .signWith(SignatureAlgorithm.HS256, onlyOfficeSecretKey)
            .compact();
    }
}
