package com.example.librarymanager;

import libraryManager.LibraryManagerApplication;
import libraryManager.config.DataInitializer;
import libraryManager.entity.User;
import libraryManager.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử cấu hình khởi động và {@link DataInitializer} của ứng dụng {@link LibraryManagerApplication}.
 */
class LibraryManagerApplicationTests {

    @Test
    void applicationHasSpringBootAnnotation() {
        assertNotNull(LibraryManagerApplication.class.getAnnotation(SpringBootApplication.class));
    }

    @Test
    void dataInitializer_createsDefaultAdminWhenMissing() throws Exception {
        UserService userService = mock(UserService.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        when(userService.existsByUsername("admin")).thenReturn(false);
        when(passwordEncoder.encode("admin")).thenReturn("encoded-admin");

        DataInitializer initializer = new DataInitializer();
        CommandLineRunner runner = initializer.createAdmin(userService, passwordEncoder);
        runner.run();

        verify(userService).save(argThat(u ->
                "admin".equals(u.getUsername())
                        && u.getRole() == User.Role.ADMIN
                        && u.getStatus() == User.Status.ACTIVE
                        && "encoded-admin".equals(u.getPassword())
        ));
    }

    @Test
    void dataInitializer_skipsWhenAdminAlreadyExists() throws Exception {
        UserService userService = mock(UserService.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        when(userService.existsByUsername("admin")).thenReturn(true);

        DataInitializer initializer = new DataInitializer();
        CommandLineRunner runner = initializer.createAdmin(userService, passwordEncoder);
        runner.run();

        verify(userService, never()).save(any());
    }
}
