package com.example.demo.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * Class User
 */
@Document(collection = "usersTest")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

  @Id
  private String id;

  @NotBlank(message = "El email no puede estar vacío")
  @Email(message = "El formato del email es inválido")
  private String email;

  @NotBlank(message = "El nombre no puede estar vacío")
  private String name;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @NotBlank(message = "El apellido paterno no puede estar vacío")
  private String lastName1;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @NotBlank(message = "El apellido materno no puede estar vacío")
  private String lastName2;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @NotNull(message = "La fecha de nacimiento no puede ser nula")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
  @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd")
  private LocalDate birthDate;

  private String phone;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @NotBlank(message = "La contraseña no puede estar vacía")
  @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
  private String password;

  @Indexed(unique = true)
  @Field("tax_id")
  private String taxId;


  @CreatedDate
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm")
  @Field("created_at")
  private LocalDateTime created_at;

  @LastModifiedDate
  @JsonIgnore
  @Field("updated_at")
  private LocalDateTime update_at;

  private List<Address> addresses;
}
