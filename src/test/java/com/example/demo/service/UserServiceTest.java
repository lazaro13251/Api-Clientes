package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @InjectMocks
  private UserService userService;

  private User user;

  @BeforeEach
  void setUp() {
    user = new User();
    user.setId("1");
    user.setName("John");
    user.setLastName1("Doe");
    user.setLastName2("Smith");
    user.setEmail("john.doe@example.com");
    user.setPassword("plainPassword123");
    user.setBirthDate(LocalDate.of(1990, 1, 1));
  }

  @Test
  void testSaveUser_Success() {
    // Arrange
    String hashedPassword = "hashedPassword123";
    when(passwordEncoder.encode("plainPassword123")).thenReturn(hashedPassword);
    when(userRepository.save(any(User.class))).thenReturn(user);

    // Act
    ResponseEntity<Object> response = userService.save(user);

    // Assert
    assertNotNull(response);
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertEquals(user, response.getBody());

    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(userCaptor.capture());
    User savedUser = userCaptor.getValue();
    assertEquals(hashedPassword, savedUser.getPassword());
  }

  @Test
  void testFindById_UserFound() {
    // Arrange
    when(userRepository.findById("1")).thenReturn(Optional.of(user));

    // Act
    User foundUser = userService.findById("1");

    // Assert
    assertNotNull(foundUser);
    assertEquals("1", foundUser.getId());
  }

  @Test
  void testFindById_UserNotFound_ThrowsException() {
    // Arrange
    when(userRepository.findById("1")).thenReturn(Optional.empty());

    // Act & Assert
    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> userService.findById("1"));
    assertEquals("Usuario no encontrado con id: 1", exception.getMessage());
  }

  @Test
  void testFindAll_UsersFound() {
    // Arrange
    when(userRepository.findAll()).thenReturn(List.of(user));

    // Act
    ResponseEntity<Object> response = userService.findAll(null);

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
  }

  @Test
  void testFindAll_WithSort() {
    // Arrange
    Sort sort = Sort.by("name").ascending();
    when(userRepository.findAll(sort)).thenReturn(List.of(user));

    // Act
    ResponseEntity<Object> response = userService.findAll("name");

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    verify(userRepository).findAll(sort);
  }

  @Test
  void testFindAll_NoUsersFound() {
    // Arrange
    when(userRepository.findAll()).thenReturn(Collections.emptyList());

    // Act
    ResponseEntity<Object> response = userService.findAll(null);

    // Assert
    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
  }

  @Test
  void testDeleteById_Success() {
    // Arrange
    when(userRepository.existsById("1")).thenReturn(true);

    // Act
    ResponseEntity<Object> response = userService.deleteById("1");

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    verify(userRepository).deleteById("1");
  }

  @Test
  void testDeleteById_NotFound() {
    // Arrange
    when(userRepository.existsById("1")).thenReturn(false);

    // Act
    ResponseEntity<Object> response = userService.deleteById("1");

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    verify(userRepository, never()).deleteById("1");
  }

  @Test
  void testPatchUser_Success() {
    // Arrange
    Map<String, Object> updates = Map.of("name", "Jane", "phone", "1234567890");
    when(userRepository.findById("1")).thenReturn(Optional.of(user));
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    ResponseEntity<User> response = userService.save("1", updates);

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    User updatedUser = response.getBody();
    assertNotNull(updatedUser);
    assertEquals("Jane", updatedUser.getName());
    assertEquals("1234567890", updatedUser.getPhone());
  }

  @Test
  void testPatchUser_UpdatePassword() {
    // Arrange
    Map<String, Object> updates = Map.of("password", "newPassword");
    when(userRepository.findById("1")).thenReturn(Optional.of(user));
    when(passwordEncoder.encode("newPassword")).thenReturn("hashedNewPassword");
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    userService.save("1", updates);

    // Assert
    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(userCaptor.capture());
    assertEquals("hashedNewPassword", userCaptor.getValue().getPassword());
  }

  @Test
  void testPatchUser_NotFound() {
    // Arrange
    Map<String, Object> updates = Map.of("name", "Jane");
    when(userRepository.findById("1")).thenReturn(Optional.empty());

    // Act
    ResponseEntity<User> response = userService.save("1", updates);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }
}
