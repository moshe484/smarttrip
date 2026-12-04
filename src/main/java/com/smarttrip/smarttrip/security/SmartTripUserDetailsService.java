package com.smarttrip.smarttrip.security;

import com.smarttrip.smarttrip.repository.AppUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SmartTripUserDetailsService implements UserDetailsService {
    private final AppUserRepository users;
    public SmartTripUserDetailsService(AppUserRepository users) {
        this.users = users;
    }
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        var user = users.findByUsernameWithSchool(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
        return new SmartTripPrincipal(user);
    }
}
