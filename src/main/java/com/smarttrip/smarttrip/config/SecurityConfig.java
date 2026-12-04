package com.smarttrip.smarttrip.config;

import com.smarttrip.smarttrip.security.AccountAuthorization;
import com.smarttrip.smarttrip.security.AuditRequestFilter;
import com.smarttrip.smarttrip.service.AuditLogService;
import org.springframework.security.web.csrf.CsrfFilter;
import com.smarttrip.smarttrip.security.SmartTripUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
public class SecurityConfig {
    private final SmartTripUserDetailsService users;
    private final PasswordEncoder encoder;
    private final AccountAuthorization accounts;
    private final AuditLogService audit;

    public SecurityConfig(SmartTripUserDetailsService users, PasswordEncoder encoder,
                          AccountAuthorization accounts, AuditLogService audit) {
        this.users = users;
        this.encoder = encoder;
        this.accounts = accounts;
        this.audit = audit;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        RequestMatcher api = request -> request.getRequestURI()
                .startsWith(request.getContextPath() + "/api/");

        http.authenticationProvider(provider)
            .addFilterBefore(new AuditRequestFilter(audit), CsrfFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/", "/login.html", "/css/smarttrip.css",
                    "/js/login.js", "/favicon.ico", "/actuator/health",
                    "/actuator/health/liveness", "/actuator/health/readiness", "/api/csrf").permitAll()
                .requestMatchers("/login", "/error").permitAll()
                .requestMatchers("/admin.html", "/js/admin.js").access((a, c) ->
                    new AuthorizationDecision(accounts.enabled(a.get())))
                .requestMatchers(HttpMethod.GET, "/api/me").access((a, c) ->
                    new AuthorizationDecision(accounts.enabled(a.get())))
                .requestMatchers(HttpMethod.POST, "/api/me/password").access((a, c) ->
                    new AuthorizationDecision(accounts.enabled(a.get())))
                .requestMatchers("/api/**").access((a, c) ->
                    new AuthorizationDecision(accounts.ready(a.get())))
                .anyRequest().denyAll())
            .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), api))
            .requestCache(c -> c.requestCache(new NullRequestCache()))
            .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
            .headers(h -> h
                .frameOptions(f -> f.deny())
                .referrerPolicy(r -> r.policy(ReferrerPolicy.NO_REFERRER))
                .contentSecurityPolicy(c -> c.policyDirectives(
                    "default-src 'self'; script-src 'self'; style-src 'self'; "
                    + "img-src 'self' data: blob:; connect-src 'self'; "
                    + "object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'")))
            .formLogin(f -> f.loginPage("/login.html").loginProcessingUrl("/login")
                .defaultSuccessUrl("/admin.html", true).failureUrl("/login.html?error").permitAll())
            .logout(l -> l.logoutSuccessUrl("/login.html?logout").invalidateHttpSession(true)
                .clearAuthentication(true).deleteCookies("JSESSIONID").permitAll());
        // CSRF, cache-control, nosniff and HTTPS HSTS retain Spring Security defaults.
        return http.build();
    }
}
