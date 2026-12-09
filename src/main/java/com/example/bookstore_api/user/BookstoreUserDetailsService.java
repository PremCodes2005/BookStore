package com.example.bookstore_api.user;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookstoreUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public BookstoreUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));

        if (!user.getPermissions().isEmpty()) {
            for (Permission permission : user.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(permission.name()));
            }
        } else if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            for (Permission permission : Permission.values()) {
                authorities.add(new SimpleGrantedAuthority(permission.name()));
            }
        }

        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword()) // already BCrypt-hashed in DB
            .authorities(authorities)
            .build();
    }
}
