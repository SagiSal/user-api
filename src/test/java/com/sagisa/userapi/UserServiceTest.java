package com.sagisa.userapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.sagisa.userapi.dto.UserRequest;
import com.sagisa.userapi.dto.UserResponse;
import com.sagisa.userapi.exception.EmailAlreadyExistsException;
import com.sagisa.userapi.exception.UserNotFoundException;
import com.sagisa.userapi.model.User;
import com.sagisa.userapi.repository.UserRepository;
import com.sagisa.userapi.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserRequest request;

    @BeforeEach
    void setUp() {
        request = new UserRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
    }

    @Test
    void shouldCreateUser() {
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.create(request);

        assertEquals(1L, response.getId());
        assertEquals(request.getName(), response.getName());
        assertEquals(request.getEmail(), response.getEmail());
        verify(userRepository).existsByEmail(request.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowWhenEmailAlreadyExistsOnCreate() {
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> userService.create(request));
        verify(userRepository).existsByEmail(request.getEmail());
    }

    @Test
    void shouldThrowWhenUserNotFoundOnGetById() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getById(1L));
    }

    @Test
    void shouldThrowWhenUserNotFoundOnDelete() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.delete(1L));
        verify(userRepository).existsById(1L);
    }

    @Test
    void shouldUpdateUser() {
        User existingUser = User.builder()
                .id(1L)
                .name("Old Name")
                .email("old@example.com")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.update(1L, request);

        assertEquals(1L, response.getId());
        assertEquals(request.getName(), response.getName());
        assertEquals(request.getEmail(), response.getEmail());
        verify(userRepository).findById(1L);
        verify(userRepository).existsByEmail(request.getEmail());
        verify(userRepository).save(any(User.class));
    }


    @Test
    void shouldThrowWhenUserNotFoundOnUpdate() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.update(1L, request));
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldGetAllUsers() {
        User user1 = User.builder()
                .id(1L)
                .name("User One")
                .email("one@example.com")
                .build();

        User user2 = User.builder()
                .id(2L)
                .name("User Two")
                .email("two@example.com")
                .build();

        Pageable pageable = PageRequest.of(0, 10);
        Page<User> page = new PageImpl<>(List.of(user1, user2), pageable, 2);

        when(userRepository.findAll(pageable)).thenReturn(page);

        Page<UserResponse> result = userService.getAll(pageable);

        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals("one@example.com", result.getContent().get(0).getEmail());
        assertEquals("two@example.com", result.getContent().get(1).getEmail());
        verify(userRepository).findAll(pageable);
    }

    
}
