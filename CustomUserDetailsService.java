package com.TaskManageMentTool_DB.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import com.TaskManageMentTool_DB.Entity.UserAuth;
import com.TaskManageMentTool_DB.Repository.UserAuthRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserAuthRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String userOfficialEmail) throws UsernameNotFoundException {
        UserAuth user = userRepo.findByUserOfficialEmail(userOfficialEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new org.springframework.security.core.userdetails.User(
                user.getUserOfficialEmail(),
                user.getPassword(),
                new java.util.ArrayList<>()
        );
    }
}