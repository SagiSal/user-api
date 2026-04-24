package com.sagisa.userapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.sagisa.userapi.controller.UserController;
import com.sagisa.userapi.dto.UserResponse;
import com.sagisa.userapi.exception.GlobalExceptionHandler;
import com.sagisa.userapi.exception.UserNotFoundException;
import com.sagisa.userapi.service.UserService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateUser() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(1L)
                .name("Sagi")
                .email("test@test.com")
                .build();

        when(userService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Sagi",
                      "email": "test@test.com"
                    }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Sagi"))
                .andExpect(jsonPath("$.email").value("test@test.com"));

        verify(userService).create(any());
    }

    @Test
    void shouldReturnBadRequestForInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Sagi",
                      "email": "invalid-email"
                    }
                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUserById() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(1L)
                .name("Sagi")
                .email("test@test.com")
                .build();

        when(userService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sagi"));
    }

    @Test
    void shouldReturn404WhenUserNotFound() throws Exception {
        when(userService.getById(1L))
                .thenThrow(new UserNotFoundException(1L));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }
}
