package com.hanbugra.security.service;

import com.hanbugra.entity.concretes.user.User;
import com.hanbugra.messages.ErrorMessages;
import com.hanbugra.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username).orElseThrow(() ->
                new UsernameNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND_WITH_USERNAME_MESSAGE, username)
                )
        );

        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getIsAdvisor(),
                user.getSsn(),
                user.getPassword(),
                user.getUserRole().getRoleType().name()
        );
    }
}
