
package com.inss.authentification.jwt;

import java.util.Arrays;
import java.util.Objects;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.inss.authentification.dao.UserDao;
import com.inss.authentification.pojo.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserDao userdao;

    private User userDetails;

    public CustomUserDetailsService(UserDao userdao) {
        this.userdao = userdao;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        log.info("Inside loadUserByUsername: {}", username);

        userDetails = userdao.findUserByEmail(username);

        if (!Objects.isNull(userDetails)) {

            return new org.springframework.security.core.userdetails.User(
                userDetails.getEmail(),
                userDetails.getPassword(),
                Arrays.asList(
                    new SimpleGrantedAuthority(userDetails.getRole())
                )
            );

        } else {

            throw new UsernameNotFoundException("User not found.");
        }
    }

    public User getUserDetail() {
        return userDetails;
    }
}
