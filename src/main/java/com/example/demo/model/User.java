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
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * Class User
 */
@Document(collection = "users")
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

  private String lastName1;
  private String lastName2;
  private String birthDate;

  @NotBlank(message = "El teléfono no puede estar vacío")
  @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$", message = "El teléfono debe ser de 10 dígitos y puede incluir código de país")
  private String phone;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @NotBlank(message = "La contraseña no puede estar vacía")
  private String password;

  @Indexed(unique = true)
  @Pattern(regexp = "^[A-Z&Ñ]{3,4}\\d{6}[A-Z0-9]{3}$", message = "El tax_id debe tener formato RFC válido")
  @Field("tax_id")
  @JsonProperty("tax_id")
  private String taxId;

  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm")
  @Field("created_at")
  @JsonProperty("created_at")
  private String createdAt;

  private List<Address> addresses;

  public void setCreatedAtWithZone(String zoneId) {
    java.time.ZonedDateTime now = java.time.ZonedDateTime.now(java.time.ZoneId.of(zoneId));
    this.createdAt = now.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
  }
}
