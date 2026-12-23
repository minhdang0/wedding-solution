package com.invitation.common.security;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.invitation.common.business.UserBusiness;
import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** API gọi được khi chưa đăng nhập: bỏ qua cookie accessToken để token hỏng không chặn đăng nhập lại. */
    private static final java.util.Set<String> PUBLIC_AUTH_PATHS = java.util.Set.of(
            "/api/auth/csrf", "/api/auth/login", "/api/auth/refresh", "/api/auth/logout");

    @Bean
    @Order(1)
    SecurityFilterChain securityFilterChain(HttpSecurity http, JsonSecurityErrorHandler errorHandler,
            JwtDecoder jwtDecoder, AuthCookies authCookies) throws Exception {
        http.securityMatcher("/api/**")
            // Trình duyệt tự gửi cookie đăng nhập nên mọi request ghi phải kèm header X-XSRF-TOKEN.
            .csrf(c -> c
                .csrfTokenRepository(csrfTokenRepository(authCookies))
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()
                .requestMatchers("/api/admin/**", "/api/users/**", "/api/auth/register").hasAuthority("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint(errorHandler)
                .accessDeniedHandler(errorHandler))
            .addFilter(cookieTokenFilter(jwtDecoder, authCookies, errorHandler));
        return http.build();
    }

    /**
     * Xác thực bằng JWT trong cookie accessToken.
     * Không dùng oauth2ResourceServer() vì nó tự bỏ kiểm tra CSRF cho mọi request đọc được token, kể cả từ cookie.
     */
    private BearerTokenAuthenticationFilter cookieTokenFilter(JwtDecoder jwtDecoder, AuthCookies authCookies,
            JsonSecurityErrorHandler errorHandler) {
        var provider = new JwtAuthenticationProvider(jwtDecoder);
        provider.setJwtAuthenticationConverter(jwtAuthenticationConverter());
        var filter = new BearerTokenAuthenticationFilter(new ProviderManager(provider));
        filter.setBearerTokenResolver(request -> {
            String path = request.getRequestURI().substring(request.getContextPath().length());
            return PUBLIC_AUTH_PATHS.contains(path) ? null : authCookies.readAccessToken(request);
        });
        filter.setAuthenticationEntryPoint(errorHandler);   // token sai hoặc hết hạn
        return filter;
    }

    /** Cookie XSRF-TOKEN không HttpOnly để frontend đọc và gửi lại trong header X-XSRF-TOKEN. */
    private static CookieCsrfTokenRepository csrfTokenRepository(AuthCookies authCookies) {
        var repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookiePath("/");
        repository.setCookieCustomizer(c -> c.secure(authCookies.isSecure()).sameSite(AuthCookies.SAME_SITE));
        return repository;
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        // Chấp nhận cả BCrypt thuần của v4 và hash {bcrypt} đã tạo trước đây.
        var encoder = new DelegatingPasswordEncoder("bcrypt", java.util.Map.of("bcrypt", new BCryptPasswordEncoder()));
        encoder.setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder());
        return encoder;
    }

    @Bean
    @Order(2)
    SecurityFilterChain adminChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/error", "/actuator/health/**").permitAll()
                .anyRequest().hasAuthority("ADMIN"))
            .formLogin(form -> form.loginPage("/login").usernameParameter("email")
                .defaultSuccessUrl("/admin", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .build();
    }

    @Bean
    UserDetailsService adminDetails(UserBusiness users) {
        return email -> {
            var account = users.findUserByEmail(email);
            if (account == null || account.getRole() != UserRole.ADMIN || account.getPasswordHash() == null) {
                throw new UsernameNotFoundException("Không tìm thấy quản trị viên");
            }
            return User.withUsername(account.getEmail()).password(account.getPasswordHash())
                    .authorities("ADMIN").accountLocked(account.getStatus() != UserStatus.ACTIVE).build();
        };
    }
}
