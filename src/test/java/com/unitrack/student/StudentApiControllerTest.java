package com.unitrack.student;

import tools.jackson.databind.ObjectMapper;
import com.unitrack.dto.StudentRegisterRequest;
import com.unitrack.dto.StudentResponse;
import com.unitrack.exception.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentApiController.class)
class StudentApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    //Test 1: API 201 Created
    @Test
    void testRegisterApi_Success() throws Exception {
        StudentRegisterRequest request = new StudentRegisterRequest();
        request.setStudentId("STU-01");
        request.setName("API User");
        request.setEmail("api@test.com");
        request.setPassword("password123");
        request.setDepartment("CSE");
        request.setBatch("Batch 1");

        StudentResponse response = new StudentResponse(1L, "STU-01", "API User", "api@test.com", "CSE", "Batch 1");

        when(studentService.register(any(StudentRegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()) // 201
                .andExpect(jsonPath("$.email").value("api@test.com"))
                .andExpect(jsonPath("$.studentId").value("STU-01"));
    }

    //Test 2: API 400 Bad Request (Validation)
    @Test
    void testRegisterApi_InvalidEmail_Returns400() throws Exception {
        StudentRegisterRequest request = new StudentRegisterRequest();
        request.setStudentId("STU-01");
        request.setName("API User");
        request.setEmail("invalid-email");
        request.setPassword("123");

        mockMvc.perform(post("/api/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()) // 400
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    //Test 3: API 409 Conflict (Duplicate)
    @Test
    void testRegisterApi_Duplicate_Returns409() throws Exception {
        StudentRegisterRequest request = new StudentRegisterRequest();
        request.setStudentId("STU-01");
        request.setName("API User");
        request.setEmail("duplicate@test.com");
        request.setPassword("password123");
        request.setDepartment("CSE");
        request.setBatch("Batch 1");

        when(studentService.register(any(StudentRegisterRequest.class)))
                .thenThrow(new DuplicateResourceException("Email is already registered"));

        mockMvc.perform(post("/api/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()) // 409
                .andExpect(jsonPath("$.message").value("Email is already registered"));
    }
}