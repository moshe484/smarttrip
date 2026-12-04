package com.smarttrip.smarttrip.security;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.AuthorityUtils;
import com.smarttrip.smarttrip.entity.AppUser;
import java.util.Objects;
public final class SmartTripPrincipal extends User {
    private final Long accountId;
    private final Long accountVersion;
    private final Long schoolId;
    private final String role;
    public SmartTripPrincipal(AppUser user) {
        super(user.getUsername(), user.getPasswordHash(), user.isEnabled(), true, true, true,
              AuthorityUtils.createAuthorityList("ROLE_" + user.getRole().name()));
        accountId = user.getId();
        accountVersion = user.getVersion();
        schoolId = user.getSchool() == null ? null : user.getSchool().getId();
        role = user.getRole().name();
    }
    public Long getAccountId() { return accountId; }
    public Long getSchoolId() { return schoolId; }
    public String getRole() { return role; }

    public boolean matches(AppUser user) {
        return user != null && Objects.equals(accountId, user.getId())
            && Objects.equals(accountVersion, user.getVersion()) && getUsername().equals(user.getUsername());
    }
}
