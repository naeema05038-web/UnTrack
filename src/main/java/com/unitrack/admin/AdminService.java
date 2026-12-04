package com.unitrack.admin;

import com.unitrack.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /** Returns the admin if credentials are valid, otherwise throws BusinessException. */
    public Admin login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException("Username and password are required", HttpStatus.BAD_REQUEST);
        }
        Admin admin = adminRepository.findByUsername(username.trim())
                .orElseThrow(() -> new BusinessException("Invalid username or password", HttpStatus.UNAUTHORIZED));
        if (!PasswordHasher.matches(password, admin.getPassword())) {
            throw new BusinessException("Invalid username or password", HttpStatus.UNAUTHORIZED);
        }
        return admin;
    }

    /** Creates the admin account only if it does not exist yet. */
    public void createIfMissing(String username, String rawPassword) {
        if (adminRepository.findByUsername(username).isEmpty()) {
            adminRepository.save(new Admin(username, PasswordHasher.hash(rawPassword)));
        }
    }
}
