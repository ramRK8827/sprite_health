package com.example.datamigration.service;

import com.example.datamigration.model.User;
import com.example.datamigration.model.UserCopy;
import com.example.datamigration.repository.UserCopyRepository;
import com.example.datamigration.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserCopyRepository userCopyRepository;

    public UserService(UserRepository userRepository, UserCopyRepository userCopyRepository) {
        this.userRepository = userRepository;
        this.userCopyRepository = userCopyRepository;
    }

    public User save(User u) { return userRepository.save(u); }

    public List<User> findAll() { return userRepository.findAll(); }

    public boolean authenticate(String email, String password) {
        return userRepository.findByEmail(email)
                .map(u -> u.getPassword() != null && u.getPassword().equals(password))
                .orElse(false);
    }

    @Transactional
    public int migrateAllToCopy() {
        List<User> users = userRepository.findAll();
        int cnt = 0;
        for (User u : users) {
            UserCopy c = new UserCopy();
            c.setId(u.getId());
            c.setName(u.getName());
            c.setDob(u.getDob());
            c.setEmail(u.getEmail());
            c.setPassword(u.getPassword());
            c.setPhone(u.getPhone());
            c.setGender(u.getGender());
            c.setAddress(u.getAddress());
            userCopyRepository.save(c);
            cnt++;
        }
        return cnt;
    }
}
