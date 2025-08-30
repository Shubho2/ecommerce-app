package com.shubho.ecommerce.util;


import com.shubho.ecommerce.model.User;
import com.shubho.ecommerce.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class AuthUtil {

    @Autowired
    UserRepository userRepository;

    public String loggedInEmail() {
        User user = getUserFromAuthContext();
        return user.getEmail();
    }

    public Long loggedInUserId() {
        User user = getUserFromAuthContext();
        return user.getUserId();
    }

    public User loggedInUser() {
        return getUserFromAuthContext();
    }

    private User getUserFromAuthContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with username: " + authentication.getName()));
    }
}
