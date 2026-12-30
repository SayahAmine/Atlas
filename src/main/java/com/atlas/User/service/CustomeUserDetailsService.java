package com.atlas.User.service;

import lombok.RequiredArgsConstructor;
import com.atlas.User.domain.User;
import com.atlas.User.repository.UserRepository;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * FIX: the previous implementation always granted "ROLE_USER" regardless of the
 * user's actual Role enum value. That meant every @PreAuthorize("hasAnyRole(...)")
 * check in the controllers (ProductController, UserController, etc.) could never
 * pass for anyone, including a super admin. This version maps the user's Role
 * (e.g. SUPER_ADMIN, ADMIN, CASHIER...) onto a matching "ROLE_<NAME>" authority,
 * which is what Spring Security's hasRole()/hasAnyRole() expect.
 *
 * Also disables the account when User.active == false, instead of always
 * returning enabled = true.
 */
@Service
@NullMarked
@RequiredArgsConstructor
public class CustomeUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));

        boolean enabled = Boolean.TRUE.equals(user.getActive());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                enabled,     // enabled - false when User.active == false
                true,        // accountNonExpired
                true,        // credentialsNonExpired
                true,        // accountNonLocked
                grantedAuthorities(user)
        );
    }

    private List<SimpleGrantedAuthority> grantedAuthorities(User user) {
        // e.g. Role.SUPER_ADMIN -> "ROLE_SUPER_ADMIN"
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }
}
