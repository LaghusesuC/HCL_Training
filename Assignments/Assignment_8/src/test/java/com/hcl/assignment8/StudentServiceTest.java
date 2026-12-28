package com.hcl.assignment8;

import com.hcl.assignment8.model.Student;
import com.hcl.assignment8.repository.StudentRepository;
import com.hcl.assignment8.service.GradeCalculator;
import com.hcl.assignment8.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService(repository, new GradeCalculator());
    }

    @Test
    void getStudentGradeReturnsCalculatedGrade() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Student(1L, "Aarav", 82)));

        String grade = service.getStudentGrade(1L);

        assertEquals("A", grade);
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void getStudentGradeThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.getStudentGrade(99L));
        verify(repository).findById(99L);
    }

    @Test
    void registerStudentSavesValidStudent() {
        Student student = new Student(2L, "Meera", 74);
        when(repository.save(student)).thenReturn(student);

        Student saved = service.registerStudent(student);

        assertEquals("Meera", saved.name());
        verify(repository).save(student);
    }

    @Test
    void registerStudentRejectsBlankNameWithoutSaving() {
        Student invalid = new Student(3L, "   ", 60);

        assertThrows(IllegalArgumentException.class, () -> service.registerStudent(invalid));
        verify(repository, never()).save(any());
    }
}
