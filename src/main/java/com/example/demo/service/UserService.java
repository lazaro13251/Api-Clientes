package com.example.demo.service;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private static final Set<String> UNMODIFIABLE_FIELDS = Set.of("id", "created_at", "update_at");


  /**
   * @param sortedBy
   * @return
   */
  public ResponseEntity<Object> findAll(String sortedBy) {
    List<User> users;
    if (sortedBy != null && !sortedBy.isEmpty()) {
      Sort sort = Sort.by(sortedBy).ascending();
      users = userRepository.findAll(sort);
    } else {
      users = userRepository.findAll();
    }

    if (users.isEmpty()) {
      log.info("No se encontraron usuarios en la base de datos");
      return ResponseEntity.noContent().build();
    }

    return ResponseEntity.ok(users);
  }


  /**
   * Find by ID
   * 
   * @param id
   * @return
   */
  public User findById(String id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
  }



  /**
   * Save User
   * 
   * @param user
   * @return
   */
  public ResponseEntity<Object> save(User user) {
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    log.info("Request: {}", user);
    User savedUser = userRepository.save(user);
    log.info("Documento guardado");
    return ResponseEntity.status(201).body(savedUser);
  }

  /**
   * Delete for ID
   * 
   * @param id
   * @return
   */
  public ResponseEntity<Object> deleteById(String id) {
    try {
      if (userRepository.existsById(id)) {
        userRepository.deleteById(id);
        log.info("Usuario eliminado exitosamente: {}", id);
        return ResponseEntity.ok("Usuario eliminado correctamente");
      } else {
        log.warn("Intento de eliminar usuario inexistente: {}", id);
        return ResponseEntity.notFound().build();
      }
    } catch (IllegalArgumentException e) {
      log.error("Formato de ID inválido para borrado: {}", id);
      return ResponseEntity.badRequest().body("ID con formato inválido");
    }
  }


  /**
   * Update User from web form
   * 
   * @param id
   * @param userDetails
   * @return
   */
  public User updateUser(String id, User userDetails) {
    User existingUser = findById(id);
    existingUser.setName(userDetails.getName());
    existingUser.setLastName1(userDetails.getLastName1());
    existingUser.setLastName2(userDetails.getLastName2());
    existingUser.setEmail(userDetails.getEmail());
    existingUser.setBirthDate(userDetails.getBirthDate());
    existingUser.setPhone(userDetails.getPhone());
    
    // Solo actualizar contraseña si se proporciona una nueva
    if (userDetails.getPassword() != null && !userDetails.getPassword().trim().isEmpty()) {
      existingUser.setPassword(passwordEncoder.encode(userDetails.getPassword()));
    }
    
    return userRepository.save(existingUser);
  }

  /**
   * Save where id Obj request
   * 
   * @param id
   * @param updates
   * @return
   */
  public ResponseEntity<User> save(String id, Map<String, Object> updates) {
    log.info("--- PATCH Dinámico para ID: {} ---", id);
    try {
      return userRepository.findById(id).map(existingUser -> {
        updates.forEach((key, value) -> {
          if (UNMODIFIABLE_FIELDS.contains(key)) {
            log.warn("Intento de modificar campo no permitido: '{}'. Ignorando.", key);
            return; // Skip unmodifiable fields
          }
          try {
            Field field = User.class.getDeclaredField(key);
            field.setAccessible(true);
            if (key.equals("password") && value instanceof String) {
              field.set(existingUser, passwordEncoder.encode((String) value));
            } else if (field.getType().equals(java.time.LocalDate.class) && value instanceof String) {
              field.set(existingUser, java.time.LocalDate.parse((String) value, java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy")));
            } else if (field.getType().equals(java.time.LocalDateTime.class) && value instanceof String) {
              field.set(existingUser, java.time.LocalDateTime.parse((String) value, java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
            } else {
              field.set(existingUser, value);
            }
            log.info("Campo '{}' actualizado a: {}", key, value);
          } catch (NoSuchFieldException e) {
            log.warn("El campo '{}' no existe en el objeto User. Ignorando.", key);
          } catch (IllegalAccessException e) {
            log.error("No se pudo acceder al campo '{}'", key);
          }
        });
        User updatedUser = userRepository.save(existingUser);
        return ResponseEntity.ok(updatedUser);
      }).orElse(ResponseEntity.notFound().build());

    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    }
  }
}
