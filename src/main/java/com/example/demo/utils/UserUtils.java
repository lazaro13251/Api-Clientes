package com.example.demo.utils;

import java.time.format.DateTimeFormatter;
import com.example.demo.model.User;

public class UserUtils {

    /**
     * Calculate RFC
     * @param user
     * @return
     */
  public static String calculateRFC(User user) {
    String name = user.getName().trim().toUpperCase();
    String lastName1 = user.getLastName1().trim().toUpperCase();
    String lastName2 = user.getLastName2().trim().toUpperCase();
    String formattedDate =
        user.getBirthDate().format(DateTimeFormatter.ofPattern(ConstUser.RFC_DATE_FORMAT));

    StringBuilder rfcBuilder = new StringBuilder();

    if (lastName1.length() >= 2) {
      rfcBuilder.append(lastName1.substring(0, 2));
    } else {
      rfcBuilder.append(lastName1);
      rfcBuilder.append("X"); // Padding
    }

    if (!lastName2.isEmpty()) {
      rfcBuilder.append(lastName2.charAt(0));
    } else {
      rfcBuilder.append("X"); // Padding
    }

    if (!name.isEmpty()) {
      rfcBuilder.append(name.charAt(0));
    } else {
      rfcBuilder.append("X"); // Padding
    }

    rfcBuilder.append(formattedDate);

    return rfcBuilder.toString();
  }

}
