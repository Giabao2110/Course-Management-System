package com.example.course_management_system.controllers;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import com.example.course_management_system.config.SecurityConfig;
import com.example.course_management_system.models.Categories;
import com.example.course_management_system.models.Courses;
import com.example.course_management_system.models.Users;
import com.example.course_management_system.services.AuthService;
import com.example.course_management_system.services.CourseService;
import com.example.course_management_system.services.CustomUserDetailsService;
import com.example.course_management_system.services.EnrollmentService;
import com.example.course_management_system.services.LessonService;
import com.example.course_management_system.services.ReviewService;
import com.example.course_management_system.services.UserService;

@WebMvcTest(controllers = CourseController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
class CourseControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean private AuthService authService;
    @MockBean private CourseService courseService;
    @MockBean private ReviewService reviewService;
    @MockBean private EnrollmentService enrollmentService;
    @MockBean private LessonService lessonService;
    @MockBean private UserService userService; // required by SecurityConfig's UserDetailsService

    private static Courses course(int id, String name) {
        Courses c = new Courses();
        ReflectionTestUtils.setField(c, "courseId", id);
        c.setName(name);
        c.setStatus("published");
        c.setImage("/images/course.png");
        c.setCategory(new Categories("Software Engineering"));
        c.setUser(new Users("teacher", "n/a", "Ada", "Lovelace", "", "teacher@example.invalid", "", "instructor"));
        return c;
    }

    @Test
    @DisplayName("Public catalogue lists courses with rating and review count per course")
    void catalogueIsPublicAndCarriesRatings() throws Exception {
        when(courseService.getAllCourses()).thenReturn(List.of(course(1, "Java"), course(2, "SQL")));
        when(reviewService.calculateAverageRating(anyInt())).thenReturn(4.5);
        when(reviewService.getReviewCount(anyInt())).thenReturn(2);

        mvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(view().name("course"))
                .andExpect(model().attribute("isAuthenticated", false))
                .andExpect(model().attributeExists("courses", "courseRatings", "courseReviewCounts"));
    }

    @Test
    @DisplayName("Unknown course id returns 404 instead of a 500 NoSuchElementException")
    void unknownCourseReturns404() throws Exception {
        when(courseService.getCourseById(99999)).thenReturn(Optional.empty());

        mvc.perform(get("/course").param("course_id", "99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Non-numeric course id is rejected as a bad request")
    void nonNumericCourseIdIsBadRequest() throws Exception {
        mvc.perform(get("/course").param("course_id", "abc"))
                .andExpect(status().isBadRequest());
    }
}
