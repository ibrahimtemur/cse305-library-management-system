/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Security configuration enforcing form login, CSRF, BCrypt, and BR-001/BR-011 RBAC rules.
 */
package edu.adu.lms.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(DemoAuthProperties.class)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${spring.h2.console.enabled:false}") boolean h2ConsoleEnabled,
            RoleBasedAuthSuccessHandler successHandler,
            MemberCirculationGuard memberCirculationGuard
    ) throws Exception {
        if (h2ConsoleEnabled) {
            http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
            http.headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
        } else {
            http.csrf(Customizer.withDefaults());
        }

        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/favicon.ico", "/error").permitAll();
            if (h2ConsoleEnabled) {
                auth.requestMatchers("/h2-console/**").hasRole("LIBRARIAN");
            }
            auth.requestMatchers("/admin/**", "/desk/**").hasRole("LIBRARIAN");
            auth.requestMatchers("/me/loans/**", "/me/reservations/**")
                    .access(memberCirculationGuard.activeMemberAuthorizationManager());
            auth.requestMatchers("/me/**").hasRole("MEMBER");
            auth.requestMatchers("/catalog/**").hasAnyRole("LIBRARIAN", "MEMBER");
            auth.anyRequest().authenticated();
        });

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(successHandler)
                .failureUrl("/login?error")
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
        );

        return http.build();
    }
}
