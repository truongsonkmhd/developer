package vn.gov.moit.config;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;
import tech.jhipster.config.JHipsterProperties;
import vn.gov.moit.security.*;
import vn.gov.moit.security.jwt.JwtAuthenticationFilter;
import vn.gov.moit.security.jwt.JwtService;

import java.text.MessageFormat;
import java.util.List;
import java.util.StringJoiner;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfiguration {

    private final JHipsterProperties jHipsterProperties;
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    public SecurityConfiguration(JHipsterProperties jHipsterProperties, JwtAuthenticationFilter jwtAuthFilter,
                                 AuthenticationProvider authenticationProvider) {
        this.jHipsterProperties = jHipsterProperties;
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationProvider = authenticationProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, MvcRequestMatcher.Builder mvc) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(
                authz ->
                    authz
                        .requestMatchers(JwtService.WHITE_LIST_URL).permitAll()
                        .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/authenticate")).permitAll()
                        .requestMatchers(mvc.pattern(HttpMethod.GET, "/api/authenticate")).permitAll()
                        .requestMatchers(mvc.pattern("/api/public/**")).permitAll()
                        // api cho việc health-check -> ko cần đăng nhập
                        .requestMatchers(mvc.pattern("/api/health-checks/**")).permitAll()
                        // cho nhiều vai trò
                        .requestMatchers(mvc.pattern("/api/admin-process/**")).hasAnyAuthority(AuthoritiesConstants.ADMIN_PROCESS)
                        .requestMatchers(mvc.pattern("/api/admin-system/**")).hasAnyAuthority(AuthoritiesConstants.ADMIN_SYSTEM)
                        .requestMatchers(mvc.pattern("/api/ws/**")).hasAnyAuthority(AuthoritiesConstants.ADMIN_SYSTEM)
                        .requestMatchers(mvc.pattern("/api/nsw/sync/**")).hasAnyAuthority(AuthoritiesConstants.ADMIN_SYSTEM)
                        .requestMatchers(mvc.pattern("/api/share-data/**")).hasAnyAuthority(AuthoritiesConstants.SHARE_DATA)
                        .requestMatchers(mvc.pattern("/api/private-info/**")).authenticated()
                        // api liên quan đến màn dashboard: sẽ cho NORMAL_USER, ADMIN_SYSTEM, ADMIN_PROCESS truy cập
                        .requestMatchers(mvc.pattern("/api/statistic/**")).hasAnyAuthority(AuthoritiesConstants.NORMAL_USER, AuthoritiesConstants.ADMIN_SYSTEM, AuthoritiesConstants.ADMIN_PROCESS)
                        .requestMatchers(mvc.pattern("/api/documents/count/**")).hasAnyAuthority(AuthoritiesConstants.NORMAL_USER, AuthoritiesConstants.ADMIN_SYSTEM, AuthoritiesConstants.ADMIN_PROCESS)
                        //
                        .requestMatchers(mvc.pattern("/api/**")).hasAnyAuthority(AuthoritiesConstants.NORMAL_USER)
                        .requestMatchers(mvc.pattern("/management/health")).permitAll()
                        .requestMatchers(mvc.pattern("/management/health/**")).permitAll()
                        .requestMatchers(mvc.pattern("/management/info")).permitAll()
                        .requestMatchers(mvc.pattern("/management/prometheus")).permitAll()
                        .requestMatchers(mvc.pattern("/management/**")).hasAuthority(AuthoritiesConstants.ADMIN)
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(
                exceptions ->
                    exceptions
                        .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                        .accessDeniedHandler(new BearerTokenAccessDeniedHandler())
            )
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    MvcRequestMatcher.Builder mvc(HandlerMappingIntrospector introspector) {
        return new MvcRequestMatcher.Builder(introspector);
    }
}
