package io.github.cristianamad0.divipola;

import java.util.Objects;

/**
 * A municipality, non-municipalized area or island of Colombia with its DANE (DIVIPOLA) code.
 *
 * @param code five-digit DANE code; its first two digits are the department code, for example
 *     {@code "05001"}
 * @param name official name in uppercase, as DANE writes it, for example {@code "MEDELLÍN"}
 * @param department the department it belongs to
 * @param type what kind of territorial unit it is
 * @param latitude latitude of its main town, in decimal degrees
 * @param longitude longitude of its main town, in decimal degrees
 */
public record Municipality(
    String code,
    String name,
    Department department,
    Type type,
    double latitude,
    double longitude) {

  /**
   * Creates a municipality.
   *
   * @param code five-digit DANE code
   * @param name official name
   * @param department its department
   * @param type kind of territorial unit
   * @param latitude latitude in decimal degrees
   * @param longitude longitude in decimal degrees
   */
  public Municipality {
    Objects.requireNonNull(code, "code");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(department, "department");
    Objects.requireNonNull(type, "type");
  }

  /**
   * Returns the name with normal capitalization, for showing to people.
   *
   * @return for example {@code "Medellín"} or {@code "El Carmen de Viboral"}
   */
  public String displayName() {
    return Names.display(name);
  }

  /** The kinds of territorial unit in DIVIPOLA. */
  public enum Type {

    /** A municipality ("Municipio"). */
    MUNICIPALITY,

    /** A non-municipalized area ("Área no municipalizada"), in Amazonas, Guainía and Vaupés. */
    NON_MUNICIPALIZED_AREA,

    /** An island ("Isla"): San Andrés. */
    ISLAND
  }
}
