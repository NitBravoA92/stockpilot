package io.github.nitbravoa92.stockpilot.tenant;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StockUserDetailsService implements UserDetailsService {

    private final Map<String, StockUser> usersByUsername;

    public StockUserDetailsService(PasswordEncoder passwordEncoder) {
        usersByUsername = Map.of(
                "maria", user(passwordEncoder, "maria", "maria-secret", "NORTH", "ROLE_CLERK"),
                "north-admin", user(passwordEncoder, "north-admin", "north-secret", "NORTH", "ROLE_ADMIN"),
                "south-clerk", user(passwordEncoder, "south-clerk", "south-secret", "SOUTH", "ROLE_CLERK")
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        StockUser user = usersByUsername.get(username);
        if (user == null) {
            throw new UsernameNotFoundException(username);
        }
        return user;
    }

    private static StockUser user(PasswordEncoder passwordEncoder, String username, String rawPassword,
                                  String tenantCode, String role) {
        return new StockUser(username, passwordEncoder.encode(rawPassword), tenantCode,
                List.of(new SimpleGrantedAuthority(role)));
    }
}
