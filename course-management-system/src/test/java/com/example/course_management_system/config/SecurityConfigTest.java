package com.example.course_management_system.config;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.example.course_management_system.controllers.AdminController;
import com.example.course_management_system.models.Users;
import com.example.course_management_system.services.CategoryService;
import com.example.course_management_system.services.CourseService;
import com.example.course_management_system.services.CustomUserDetailsService;
import com.example.course_management_system.services.EnrollmentService;
import com.example.course_management_system.services.LessonService;
import com.example.course_management_system.services.ReviewService;
import com.example.course_management_system.services.SpecializationService;
import com.example.course_management_system.services.UserService;

/**
 * Exercises the real SecurityFilterChain from SecurityConfig: BCrypt login,
 * role-based redirects and access rules for the /admin area.
 */
@WebMvcTest(controllers = AdminController.class)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean private UserService userService;
    @MockBean private CourseService courseService;
    @MockBean private CategoryService categoryService;
    @MockBean private LessonService lessonService;
    @MockBean private EnrollmentService enrollmentService;
    @MockBean private ReviewService reviewService;
    @MockBean private SpecializationService specializationService;

    private Users storedUser(String username, String rawPassword, String role) {
        return new Users(username, passwordEncoder.encode(rawPassword), "Test", "User", "", username + "@example.invalid", "", role);
    }

    @Test
    @DisplayName("PasswordEncoder bean is BCrypt and never stores plain text")
    void passwordEncoderIsBcrypt() {
        assertInstanceOf(BCryptPasswordEncoder.class, passwordEncoder);
        String hash = passwordEncoder.encode("StudentPassword123!");
        assertNotEquals("StudentPassword123!", hash);
        assertTrue(passwordEncoder.matches("StudentPassword123!", hash));
        assertFalse(passwordEncoder.matches("wrong", hash));
        assertNotEquals(hash, passwordEncoder.encode("StudentPassword123!"), "each hash must use a fresh salt");
    }

    @Test
    @DisplayName("Student with correct password logs in against a BCrypt hash and is sent to /")
    void studentLoginWithBcryptHash() throws Exception {
        when(userService.getUserByUsername("alice")).thenReturn(storedUser("alice", "s3cret!", "student"));

        mvc.perform(formLogin().user("alice").password("s3cret!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Admin login is redirected to /admin")
    void adminLoginRedirectsToAdmin() throws Exception {
        when(userService.getUserByUsername("root")).thenReturn(storedUser("root", "adm1n!", "admin"));

        mvc.perform(formLogin().user("root").password("adm1n!"))
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    @DisplayName("Wrong password is rejected")
    void wrongPasswordIsRejected() throws Exception {
        when(userService.getUserByUsername("alice")).thenReturn(storedUser("alice", "s3cret!", "student"));

        mvc.perform(formLogin().user("alice").password("guess"))
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    @DisplayName("Anonymous user is sent to the login page for /admin")
    void anonymousCannotOpenAdmin() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/login")));
    }

    @Test
    @DisplayName("Student role gets 403 on admin-only delete endpoint")
    void studentCannotDeleteCourses() throws Exception {
        mvc.perform(get("/admin/delete-course/1").with(user("alice").authorities(() -> "student")))
                .andExpect(status().isForbidden());
    }
}
