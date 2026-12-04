package com.unitrack.course;

import com.unitrack.dto.CourseRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bean Validation test: checks the annotations on CourseRequest (@NotBlank, @NotNull, @Positive, @Size)
 * directly, without Spring and without a database. These annotations are what the web form and the REST API use.
 */
class CourseRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    private static CourseRequest valid() {
        return new CourseRequest("CSE101", "Intro to Programming", 3.0, 40);
    }

    private static Set<String> invalidFields(CourseRequest request) {
        return validator.validate(request).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    // TC-VAL-01: valid request
    @Test
    void validRequestHasNoViolations() {
        assertTrue(validator.validate(valid()).isEmpty());
    }

    // TC-VAL-02: course code null, empty or only spaces
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void blankCourseCodeIsInvalid(String code) {
        CourseRequest r = valid();
        r.setCourseCode(code);
        assertTrue(invalidFields(r).contains("courseCode"));
    }

    // TC-VAL-03: course name null, empty or only spaces
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void blankCourseNameIsInvalid(String name) {
        CourseRequest r = valid();
        r.setCourseName(name);
        assertTrue(invalidFields(r).contains("courseName"));
    }

    // TC-VAL-04: credit zero or negative
    @ParameterizedTest
    @ValueSource(doubles = {0, -1, -0.5})
    void nonPositiveCreditIsInvalid(double credit) {
        CourseRequest r = valid();
        r.setCredit(credit);
        Set<ConstraintViolation<CourseRequest>> violations = validator.validate(r);
        assertEquals(1, violations.size());
        assertEquals("Credit must be greater than zero", violations.iterator().next().getMessage());
    }

    // TC-VAL-05: credit missing
    @Test
    void missingCreditIsInvalid() {
        CourseRequest r = valid();
        r.setCredit(null);
        assertTrue(invalidFields(r).contains("credit"));
    }

    // TC-VAL-06: capacity zero or negative
    @ParameterizedTest
    @ValueSource(ints = {0, -1, -40})
    void nonPositiveCapacityIsInvalid(int capacity) {
        CourseRequest r = valid();
        r.setCapacity(capacity);
        assertTrue(invalidFields(r).contains("capacity"));
    }

    // TC-VAL-07: capacity missing
    @Test
    void missingCapacityIsInvalid() {
        CourseRequest r = valid();
        r.setCapacity(null);
        assertTrue(invalidFields(r).contains("capacity"));
    }

    // TC-VAL-08: boundary of course code length (max 30): 30 is valid, 31 is invalid
    @Test
    void courseCodeLengthBoundary() {
        CourseRequest ok = valid();
        ok.setCourseCode("A".repeat(30));
        assertTrue(validator.validate(ok).isEmpty());

        CourseRequest tooLong = valid();
        tooLong.setCourseCode("A".repeat(31));
        assertTrue(invalidFields(tooLong).contains("courseCode"));
    }

    // TC-VAL-09: boundary of course name length (max 100): 100 is valid, 101 is invalid
    @Test
    void courseNameLengthBoundary() {
        CourseRequest ok = valid();
        ok.setCourseName("N".repeat(100));
        assertTrue(validator.validate(ok).isEmpty());

        CourseRequest tooLong = valid();
        tooLong.setCourseName("N".repeat(101));
        assertTrue(invalidFields(tooLong).contains("courseName"));
    }
}
