package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EncryptionService encryptionService;
    private final MongoTemplate mongoTemplate;
    private static final Set<String> UNMODIFIABLE_FIELDS = Set.of("id", "created_at");

    @Value("${app.timezone}")
    private String timezone;

    public ResponseEntity<Object> findAll(String sortedBy, String filter) {
        Query query = new Query();

        // Implement Filtering
        if (filter != null && !filter.isEmpty()) {
            // Requirement specifies filter=[attribute]+[co|eq|sw|ew]+[value]
            // The split by space assumes the user sends it with spaces, but the requirement says "+" 
            // example: /users?filter=name+co+user
            // In Spring, "+" in query params is often interpreted as space.
            String[] parts = filter.split(" ");
            if (parts.length >= 3) {
                String attribute = parts[0];
                String operator = parts[1];
                String value = parts[2];

                if (attribute.equals("tax_id")) attribute = "taxId";

                switch (operator) {
                    case "co": // contains
                        query.addCriteria(Criteria.where(attribute).regex(value, "i"));
                        break;
                    case "eq": // equal
                        query.addCriteria(Criteria.where(attribute).is(value));
                        break;
                    case "sw": // starts with
                        query.addCriteria(Criteria.where(attribute).regex("^" + value, "i"));
                        break;
                    case "ew": // ends with
                        query.addCriteria(Criteria.where(attribute).regex(value + "$", "i"));
                        break;
                    default:
                        log.warn("Operador desconocido: {}", operator);
                }
            }
        }

        // Implement Sorting
        if (sortedBy != null && !sortedBy.isEmpty()) {
            query.with(Sort.by(sortedBy).ascending());
        }

        List<User> users = mongoTemplate.find(query, User.class);

        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(users);
    }

    public User findById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
    }

    public ResponseEntity<Object> save(User user) {
        if (user.getId() == null || user.getId().isEmpty()) {
            user.setId(UUID.randomUUID().toString());
        }

        user.setPassword(encryptionService.encrypt(user.getPassword()));
        // Madagascar Timezone (from properties)
        user.setCreatedAtWithZone(timezone);

        User savedUser = userRepository.save(user);
        return ResponseEntity.status(201).body(savedUser);
    }

    public ResponseEntity<Object> deleteById(String id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok("Usuario eliminado correctamente");
        }
        return ResponseEntity.notFound().build();
    }

    public User update(String id, User userDetails) {
        User existingUser = findById(id);
        existingUser.setName(userDetails.getName());
        existingUser.setEmail(userDetails.getEmail());
        existingUser.setPhone(userDetails.getPhone());
        existingUser.setTaxId(userDetails.getTaxId());
        
        if (userDetails.getPassword() != null && !userDetails.getPassword().trim().isEmpty()) {
            existingUser.setPassword(encryptionService.encrypt(userDetails.getPassword()));
        }
        
        return userRepository.save(existingUser);
    }

    public ResponseEntity<User> patch(String id, Map<String, Object> updates) {
        return userRepository.findById(id).map(existingUser -> {
            updates.forEach((key, value) -> {
                if (UNMODIFIABLE_FIELDS.contains(key)) return;
                try {
                    Field field = User.class.getDeclaredField(key);
                    field.setAccessible(true);
                    if (key.equals("password")) {
                        field.set(existingUser, encryptionService.encrypt((String) value));
                    } else if (key.equals("tax_id")) {
                        existingUser.setTaxId((String) value);
                    } else {
                        field.set(existingUser, value);
                    }
                } catch (Exception e) {
                    log.warn("No se pudo actualizar el campo: {}", key);
                }
            });
            return ResponseEntity.ok(userRepository.save(existingUser));
        }).orElse(ResponseEntity.notFound().build());
    }
}
