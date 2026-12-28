package com.hcl.assignment8;

import com.hcl.assignment8.controller.StudentController;
import com.hcl.assignment8.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Test
    void getGradeReturns200ForExistingStudent() throws Exception {
        when(studentService.getStudentGrade(1L)).thenReturn("A");

        mockMvc.perform(get("/api/v1/students/1/grade"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.grade").value("A"));
    }

    @Test
    void getGradeReturns404WhenStudentMissing() throws Exception {
        when(studentService.getStudentGrade(99L)).thenThrow(new NoSuchElementException("Student not found: 99"));

        mockMvc.perform(get("/api/v1/students/99/grade"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found: 99"));
    }
}
