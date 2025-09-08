package vn.gov.moit.security.jwt;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import tech.jhipster.config.JHipsterProperties;
import vn.gov.moit.config.SecurityConfiguration;
import vn.gov.moit.config.SecurityJwtConfiguration;
import vn.gov.moit.config.WebConfigurer;
import vn.gov.moit.management.SecurityMetersService;
import vn.gov.moit.repository.UserRepository;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        JHipsterProperties.class,
        WebConfigurer.class,
        JwtAuthenticationFilter.class,
        JwtService.class,
        UserDetailsService.class,
        UserRepository.class,

        SecurityConfiguration.class,
        SecurityJwtConfiguration.class,

        SecurityMetersService.class,
        JwtAuthenticationTestUtils.class,
    }
)
public @interface AuthenticationIntegrationTest {
}
