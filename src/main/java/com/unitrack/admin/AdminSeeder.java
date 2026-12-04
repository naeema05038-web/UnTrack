package com.unitrack.admin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates the preconfigured MVP admin account on startup (password is stored hashed). */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final AdminService adminService;
    private final String username;
    private final String password;

    public AdminSeeder(AdminService adminService,
                       @Value("${unitrack.admin.username:admin}") String username,
                       @Value("${unitrack.admin.password:admin123}") String password) {
        this.adminService = adminService;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        adminService.createIfMissing(username, password);
    }
}
