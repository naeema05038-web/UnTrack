package com.unitrack.admin;

import com.unitrack.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock AdminRepository adminRepository;
    @InjectMocks AdminService adminService;

    private Admin admin() {
        return new Admin("admin", PasswordHasher.hash("secret123"));
    }

    // TC-ADM-01: valid credentials
    @Test
    void validLogin() {
        when(adminRepository.findByUsername("admin")).thenReturn(Optional.of(admin()));
        Admin result = adminService.login("admin", "secret123");
        assertEquals("admin", result.getUsername());
    }

    // TC-ADM-02: invalid username
    @Test
    void invalidUsername() {
        when(adminRepository.findByUsername("wrong")).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> adminService.login("wrong", "secret123"));
    }

    // TC-ADM-03: invalid password
    @Test
    void invalidPassword() {
        when(adminRepository.findByUsername("admin")).thenReturn(Optional.of(admin()));
        assertThrows(BusinessException.class, () -> adminService.login("admin", "wrong-password"));
    }

    // TC-ADM-04: empty fields (never reaches the database)
    @ParameterizedTest
    @CsvSource(value = {"'',''", "admin,''", "'',secret123", "'   ',secret123"})
    void emptyFieldsAreRejected(String username, String password) {
        assertThrows(BusinessException.class, () -> adminService.login(username, password));
        verifyNoInteractions(adminRepository);
    }

    // TC-ADM-05: password is stored hashed, never as plain text
    @Test
    void passwordIsHashed() {
        String hash = PasswordHasher.hash("secret123");
        assertNotEquals("secret123", hash);
        assertTrue(PasswordHasher.matches("secret123", hash));
        assertFalse(PasswordHasher.matches("other", hash));
    }
}
