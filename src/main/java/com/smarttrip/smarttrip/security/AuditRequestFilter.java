package com.smarttrip.smarttrip.security;

import com.smarttrip.smarttrip.entity.AuditLog;
import com.smarttrip.smarttrip.service.AuditLogService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.regex.Pattern;

// Registered only inside the Spring Security chain, not as a servlet bean.
public class AuditRequestFilter extends OncePerRequestFilter {
    private static final Logger LOG = LoggerFactory.getLogger(AuditRequestFilter.class);
    private static final Pattern SCHOOL_ROUTE = Pattern.compile(
        "/api/schools(?:/([0-9]{1,18})(?:/(?:licenses|users|grades|classes|events|suppliers|participants|buses|quotes|expenses|payments|documents|tasks)(?:/[0-9]{1,18}(?:/(?:participants|buses|quotes|expenses|payments|documents|tasks|approve|cancel|credentials|download))?)?)?)?");
    private final AuditLogService audit;

    public AuditRequestFilter(AuditLogService audit) { this.audit = audit; }

    private static SmartTripPrincipal principal() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated()
            && auth.getPrincipal() instanceof SmartTripPrincipal p ? p : null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String method = request.getMethod();
        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean post = "POST".equals(method);
        boolean mutation = post || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method);
        boolean login = post && path.equals("/login");
        boolean logout = post && path.equals("/logout");
        boolean own = post && (path.equals("/api/me/password") || path.equals("/api/me/credentials"));
        var match = SCHOOL_ROUTE.matcher(path);
        boolean schoolRoute = match.matches();
        boolean download = schoolRoute && "GET".equals(method) && path.endsWith("/download");
        if (!(login || logout || own || (schoolRoute && mutation) || download)) {
            chain.doFilter(request, response);
            return;
        }
        Long targetSchool = schoolRoute && match.group(1) != null ? Long.valueOf(match.group(1)) : null;
        SmartTripPrincipal actor = login ? null : principal();
        boolean completed = false;
        try {
            chain.doFilter(request, response);
            completed = true;
        } finally {
            int status = completed ? response.getStatus() : 500;
            String location = response.getHeader("Location");
            boolean loginOk = login && completed && status == 302 && principal() != null
                && location != null && location.endsWith("/admin.html");
            boolean logoutOk = logout && completed && status == 302 && actor != null
                && location != null && location.endsWith("/login.html?logout");
            if (loginOk) actor = principal();
            String action = login ? "LOGIN" : logout ? "LOGOUT" : download ? "DOCUMENT_DOWNLOAD"
                : own || path.endsWith("/credentials") ? "CREDENTIAL_CHANGE"
                : path.endsWith("/approve") ? "APPROVE" : path.endsWith("/cancel") ? "CANCEL"
                : post ? "CREATE" : "DELETE".equals(method) ? "DELETE" : "UPDATE";
            String outcome = (loginOk || logoutOk || (!login && !logout && status >= 200 && status < 300))
                ? "SUCCESS" : status == 401 || status == 403 ? "DENIED" : "FAILED";
            try {
                audit.record(new AuditLog(actor == null ? null : actor.getAccountId(),
                    actor == null ? null : actor.getSchoolId(), targetSchool,
                    actor == null ? null : actor.getRole(), action, method, path, status, outcome));
            } catch (RuntimeException ex) {
                // Do not expose secrets or turn a committed business operation into a retry.
                LOG.error("Audit persistence failed; action={}, status={}", action, status);
            }
        }
    }
}
