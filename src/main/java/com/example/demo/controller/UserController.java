package com.example.demo.controller;

import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/users")
@Slf4j
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  /**
   * Controller all users sortedBy
   * 
   * @param sortedBy
   * @return
   */
  @GetMapping
  public ResponseEntity<Object> getAllUsers(@RequestParam(required = false) String sortedBy) {
    log.info("GET -> /api/v1/users");
    return userService.findAll(sortedBy);
  }


  /**
   * Controller get User for ID
   * 
   * @param id
   * @return
   */
  @GetMapping("/{id}")
  public ResponseEntity<User> getUserById(@PathVariable String id) {
    log.info("GET -> /api/v1/users/{}", id);
    User user = userService.findById(id);
    return ResponseEntity.ok(user);
  }

  /**
   * Controller build new User
   * 
   * @param user
   * @return
   */
  @PostMapping
  public ResponseEntity<Object> createUser(@Valid @RequestBody User user) {
    log.info("POST -> /api/v1/users Request {}", user);
    return userService.save(user);
  }

  /**
   * Controller delete User for ID
   * 
   * @param id
   * @return
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Object> deleteUser(@PathVariable String id) {
    log.info("DELETE -> /api/v1/users/{}", id);
    return userService.deleteById(id);
  }

  /**
   * Controller update for ID
   * 
   * @param id
   * @param updates
   * @return
   */
  @PatchMapping("/{id}")
  public ResponseEntity<User> patchUser(@PathVariable String id,
      @RequestBody Map<String, Object> updates) {
    log.info("PATCH -> /api/v1/users/{}", id);
    return userService.save(id, updates);
  }

  @ExceptionHandler(RuntimeException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
    log.error("Error: Usuario no encontrado - {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<Map<String, String>> handleValidationExceptions(
      MethodArgumentNotValidException ex) {
    Map<String, String> errors = ex.getBindingResult().getAllErrors().stream()
        .collect(Collectors.toMap(error -> ((FieldError) error).getField(),
            error -> error.getDefaultMessage(), (msg1, msg2) -> msg1 + ", " + msg2));
    log.error("Error de validación: {}", errors);
    return ResponseEntity.badRequest().body(errors);
  }

}
