package com.mittal.shopping.common.security;

import com.mittal.shopping.modules.user.entity.User;
import com.mittal.shopping.modules.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("No user found")
                );

        System.out.println("User email: " + user.getEmail());
        System.out.println("User role: " + user.getRole());
        System.out.println("Granted authority: ROLE_" + user.getRole().name());

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(
                    new SimpleGrantedAuthority(
                            "ROLE_" + user.getRole().name()
                    )
                )
                .build();

    }

}
