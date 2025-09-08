package vn.gov.moit.security.jwt;

import com.groupdocs.conversion.internal.c.a.i.internal.lV.is;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.gov.moit.security.AuthoritiesConstants;
import vn.gov.moit.service.custom.auth.AuthenticationService;
import vn.gov.moit.service.dto.custom.response.auth.UserBytResponse;
import vn.gov.moit.util.CacheUtil;
import vn.gov.moit.util.customCache.CustomCache;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
//    private final TokenRepository tokenRepository;

    private final CacheUtil cacheUtil;

    private final AuthenticationService authenticationService;


    @Value("${security.while-list-ip}")
    private List<String> WHITE_LIST_IP;

    @Value("${security.internal-app-token}")
    private String INTERNAL_APP_TOKEN;

    @Value("${admin-user-default.username:ADMIN}")
    private String ADMIN_USERNAME;

    @Autowired
    private final CustomCache<String, UserBytResponse> bytUserCustomCache;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (request.getServletPath().contains("/api/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String appToken = request.getHeader("AppToken");
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        String userEmail = "";

        // nếu là request từ những IP cho phép -> tự dộng đăng nhập bằng ADMIN
        if ((appToken != null && INTERNAL_APP_TOKEN.equals(appToken)) ||
            (authHeader == null && WHITE_LIST_IP.stream().anyMatch(whiteIP -> whiteIP.equals(request.getRemoteAddr())))){
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(ADMIN_USERNAME);
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
            );
            authToken.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
            );
            SecurityContextHolder.getContext().setAuthentication(authToken);

            filterChain.doFilter(request, response);
            return;
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
         jwt = authHeader.substring(7);
        if (jwt != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails;
            UserBytResponse userBytResponse = this.bytUserCustomCache.get(jwt);
            if (userBytResponse == null) {    // kiểm tra trên cached đăng nhạp với eID nếu ko có thì kiểm tra trên cached user nội bộ
                boolean isInternalUser = true;
                try {
                    userEmail = jwtService.extractUsername(jwt);
                }catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    isInternalUser = false;
                }
                if(isInternalUser){
                    if(this.cacheUtil.getMapTokenUserDetail().containsKey(jwt)){
                        userDetails = this.cacheUtil.getMapTokenUserDetail().get(jwt);
                    }else{
                        userDetails = this.userDetailsService.loadUserByUsername(userEmail);
                        if(userDetails != null){
                            this.cacheUtil.updateMapTokenUserDetail(jwt, userDetails);
                        }
                    }
                    if (jwtService.isTokenValid(jwt, userDetails) /*&& isTokenValid*/) {
                        authenticateUser(request, userDetails);
                    }
                } else { // nếu không phải là User nội bộ
                    // call lên hệ thông BYT để check
                    try {
                        userBytResponse = authenticationService.fetchUserInfo(jwt);
                        if(userBytResponse!=null) {
                            userDetails = new MyUserDetail(userBytResponse);
                            authenticateUser(request, userDetails);
                        }
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }else{
                userDetails = new MyUserDetail(userBytResponse);
                authenticateUser(request, userDetails);
            }

//            var isTokenValid = tokenRepository.findByToken(jwt)
//                .map(t -> !t.isExpired() && !t.isRevoked())
//                .orElse(false);

        }
        filterChain.doFilter(request, response);
    }

    private void authenticateUser(HttpServletRequest request, UserDetails userDetails) {
        UsernamePasswordAuthenticationToken authToken =
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

}
