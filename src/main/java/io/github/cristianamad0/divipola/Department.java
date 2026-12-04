package io.github.cristianamad0.divipola;

import java.util.Objects;

/**
 * A department of Colombia (or Bogotá, D.C.) with its DANE code.
 *
 * @param code two-digit DANE code, for example {@code "05"}
 * @param name official name in uppercase, as DANE writes it, for example {@code "ANTIOQUIA"}
 */
public record Department(String code, String name) {

  /**
   * Creates a department.
   *
   * @param code two-digit DANE code
   * @param name official name
   */
  public Department {
    Objects.requireNonNull(code, "code");
    Objects.requireNonNull(name, "name");
  }

  /**
   * Returns the name with normal capitalization, for showing to people.
   *
   * @return for example {@code "Antioquia"} or {@code "Bogotá, D.C."}
   */
  public String displayName() {
    return Names.display(name);
  }
}
