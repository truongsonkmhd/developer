package vn.gov.moit.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.gov.moit.util.CacheUtil;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
//    private final TokenRepository tokenRepository;

    private final CacheUtil cacheUtil;


    @Value("${security.while-list-ip}")
    private List<String> WHITE_LIST_IP;

    @Value("${security.internal-app-token}")
    private String INTERNAL_APP_TOKEN;

    @Value("${admin-user-default.username:ADMIN}")
    private String ADMIN_USERNAME;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (request.getServletPath().contains("/api/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String appToken = request.getHeader("AppToken");
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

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
        userEmail = jwtService.extractUsername(jwt);
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails;
            if(this.cacheUtil.getMapTokenUserDetail().containsKey(jwt)){
                userDetails = this.cacheUtil.getMapTokenUserDetail().get(jwt);
            }else{
                userDetails = this.userDetailsService.loadUserByUsername(userEmail);
                this.cacheUtil.updateMapTokenUserDetail(jwt, userDetails);
            }
//            var isTokenValid = tokenRepository.findByToken(jwt)
//                .map(t -> !t.isExpired() && !t.isRevoked())
//                .orElse(false);
            if (jwtService.isTokenValid(jwt, userDetails) /*&& isTokenValid*/) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
                );
                authToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}
