package com.example.course_management_system.services;

import com.example.course_management_system.models.Courses;
import com.example.course_management_system.models.Enrollments;
import com.example.course_management_system.models.Users;
import com.example.course_management_system.repositories.EnrollmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private Users testStudent;
    private Courses testCourse;
    private Enrollments activeEnrollment;

    @BeforeEach
    void setUp() {
        testStudent = new Users();
        org.springframework.test.util.ReflectionTestUtils.setField(testStudent, "userId", 101);
        testStudent.setUsername("student1");
        testStudent.setRole("student");

        testCourse = new Courses();
        org.springframework.test.util.ReflectionTestUtils.setField(testCourse, "courseId", 202);
        testCourse.setName("Spring Boot & Cloud Fundamentals");

        activeEnrollment = new Enrollments();
        org.springframework.test.util.ReflectionTestUtils.setField(activeEnrollment, "enrollId", 1);
        activeEnrollment.setUser(testStudent);
        activeEnrollment.setCourse(testCourse);
        activeEnrollment.setStatus("learning");
    }

    @Test
    @DisplayName("Should retrieve active learning enrollments for student")
    void testGetEnrollmentsByUserIdWithStatus() {
        when(enrollmentRepository.findByUser_UserIdAndStatus(101, "learning"))
                .thenReturn(Collections.singletonList(activeEnrollment));

        List<Enrollments> result = enrollmentService.getEnrollmentsByUserIdWithStatus(101, "learning");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("learning", result.get(0).getStatus());
        assertEquals(202, result.get(0).getCourse().getCourseId());
        verify(enrollmentRepository, times(1)).findByUser_UserIdAndStatus(101, "learning");
    }

    @Test
    @DisplayName("Should return empty list when student has no completed courses")
    void testGetEnrollmentsEmptyForCompletedStatus() {
        when(enrollmentRepository.findByUser_UserIdAndStatus(101, "completed"))
                .thenReturn(Collections.emptyList());

        List<Enrollments> result = enrollmentService.getEnrollmentsByUserIdWithStatus(101, "completed");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(enrollmentRepository, times(1)).findByUser_UserIdAndStatus(101, "completed");
    }

    @Test
    @DisplayName("Should retrieve all enrollments for a specific course")
    void testGetEnrollmentsByCourseId() {
        Enrollments secondEnrollment = new Enrollments();
        org.springframework.test.util.ReflectionTestUtils.setField(secondEnrollment, "enrollId", 2);
        secondEnrollment.setCourse(testCourse);
        secondEnrollment.setStatus("completed");

        when(enrollmentRepository.findByCourse_CourseId(202))
                .thenReturn(Arrays.asList(activeEnrollment, secondEnrollment));

        List<Enrollments> result = enrollmentService.getEnrollmentsByCourseId(202);

        assertEquals(2, result.size());
        verify(enrollmentRepository, times(1)).findByCourse_CourseId(202);
    }
}
