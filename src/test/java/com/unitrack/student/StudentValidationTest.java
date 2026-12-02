package com.unitrack.student;

import com.unitrack.dto.StudentLoginRequest;
import com.unitrack.dto.StudentRegisterRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class StudentValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    private StudentRegisterRequest validRequest() {
        StudentRegisterRequest r = new StudentRegisterRequest();
        r.setStudentId("STU-001");
        r.setName("Sample Student");
        r.setEmail("student@example.com");
        r.setPassword("secret123");
        r.setDepartment("Software Engineering");
        r.setBatch("7");
        return r;
    }

    @Test
    void validRegistration_hasNoViolations() {
        assertTrue(validator.validate(validRequest()).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"plainaddress", "@no-user.com", "two@@at.com", ""})
    void invalidEmail_isRejected(String email) {
        StudentRegisterRequest r = validRequest();
        r.setEmail(email);
        assertFalse(validator.validateProperty(r, "email").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void emptyName_isRejected(String name) {
        StudentRegisterRequest r = validRequest();
        r.setName(name);
        assertFalse(validator.validateProperty(r, "name").isEmpty());
    }

    // Password length boundary (min 6): "" and 5 chars invalid | 6 and 7 chars valid
    @ParameterizedTest
    @CsvSource({"'',false", "12345,false", "123456,true", "1234567,true"})
    void passwordLength_boundary(String password, boolean expectedValid) {
        StudentRegisterRequest r = validRequest();
        r.setPassword(password);
        assertEquals(expectedValid, validator.validateProperty(r, "password").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"'',''", "'  ',x", "a@b.com,''"})
    void loginEmptyFields_isRejected(String email, String password) {
        StudentLoginRequest r = new StudentLoginRequest();
        r.setEmail(email);
        r.setPassword(password);
        assertFalse(validator.validate(r).isEmpty());
    }
}
