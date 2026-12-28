package com.transaction.boot.service;

import com.transaction.boot.DAO.UserDAO;
import com.transaction.boot.DTO.userDTO;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoginUserService implements UserDetailsService {
    private final UserDAO userDao;

    public LoginUserService(UserDAO userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String lowerUsername = username.toLowerCase();
        List<userDTO> userList = userDao.findUserByID(lowerUsername);

        if (userList.isEmpty()) {
            throw new UsernameNotFoundException("예외발생!!");
        }
        userDTO found = userList.get(0);
        return User.withUsername(found.getUserID())
                .password(found.getUserPass())
                .roles(found.getUserRole())
                .disabled(found.getEnabled().equals("N"))
                .build();
    }
}
