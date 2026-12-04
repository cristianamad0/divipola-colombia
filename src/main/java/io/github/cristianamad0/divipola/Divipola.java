package io.github.cristianamad0.divipola;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Departments and municipalities of Colombia with their DANE codes (DIVIPOLA).
 *
 * <p>The data comes from DANE's dataset "DIVIPOLA- Códigos municipios" on datos.gov.co (rows
 * updated on 24 January 2025), licensed CC BY-SA 4.0: 33 departments (including Bogotá, D.C.) and
 * 1 122 territorial units (1 103 municipalities, 18 non-municipalized areas and 1 island).
 *
 * <pre>{@code
 * Divipola.municipality("05001");          // Medellín
 * Divipola.municipalitiesOf("05").size();  // 125
 * Divipola.search("bogota");               // [Bogotá, D.C.]
 * }</pre>
 */
public final class Divipola {

  /** Where the data comes from, for attribution. */
  public static final String SOURCE =
      "DANE, \"DIVIPOLA- Códigos municipios\" (datos.gov.co, gdxc-w37w), updated 2025-01-24, CC BY-SA 4.0";

  private static final String RESOURCE = "divipola.csv";

  private Divipola() {}

  /**
   * Lists the departments, ordered by code.
   *
   * @return the 33 departments
   */
  public static List<Department> departments() {
    return Data.INSTANCE.departments;
  }

  /**
   * Finds a department by its DANE code.
   *
   * @param code two-digit code, for example {@code "05"}; a one-digit code such as {@code "5"} also
   *     works
   * @return the department, or empty
   */
  public static Optional<Department> department(String code) {
    Objects.requireNonNull(code, "code");
    return Optional.ofNullable(Data.INSTANCE.departmentsByCode.get(pad(code.trim(), 2)));
  }

  /**
   * Lists every municipality, non-municipalized area and island, ordered by code.
   *
   * @return the 1 122 territorial units
   */
  public static List<Municipality> municipalities() {
    return Data.INSTANCE.municipalities;
  }

  /**
   * Finds a municipality by its DANE code.
   *
   * @param code five-digit code, for example {@code "05001"}; {@code "5001"} also works
   * @return the municipality, or empty
   */
  public static Optional<Municipality> municipality(String code) {
    Objects.requireNonNull(code, "code");
    return Optional.ofNullable(Data.INSTANCE.municipalitiesByCode.get(pad(code.trim(), 5)));
  }

  /**
   * Lists the municipalities of a department, ordered by code.
   *
   * @param departmentCode two-digit code, for example {@code "05"}
   * @return the municipalities; empty if the department does not exist
   */
  public static List<Municipality> municipalitiesOf(String departmentCode) {
    Objects.requireNonNull(departmentCode, "departmentCode");
    return Data.INSTANCE.byDepartment.getOrDefault(pad(departmentCode.trim(), 2), List.of());
  }

  /**
   * Searches municipalities by name, ignoring case, accents and punctuation.
   *
   * <p>Exact name matches come first, then names that start with the text, then names that
   * contain it.
   *
   * @param text part of the name, for example {@code "bogota"} or {@code "carmen"}
   * @return the matches; empty if the text is blank
   */
  public static List<Municipality> search(String text) {
    Objects.requireNonNull(text, "text");
    String key = Names.key(text);
    if (key.isEmpty()) {
      return List.of();
    }
    List<Municipality> exact = new ArrayList<>();
    List<Municipality> prefix = new ArrayList<>();
    List<Municipality> contains = new ArrayList<>();
    for (Municipality m : municipalities()) {
      String name = Names.key(m.name());
      if (name.equals(key)) {
        exact.add(m);
      } else if (name.startsWith(key)) {
        prefix.add(m);
      } else if (name.contains(key)) {
        contains.add(m);
      }
    }
    List<Municipality> result = new ArrayList<>(exact);
    result.addAll(prefix);
    result.addAll(contains);
    return List.copyOf(result);
  }

  /**
   * Finds a municipality by its name and its department's name, ignoring case and accents. Useful
   * when a form gives names instead of codes; many names repeat across departments.
   *
   * @param departmentName for example {@code "Antioquia"}
   * @param municipalityName for example {@code "Medellin"}
   * @return the municipality, or empty
   */
  public static Optional<Municipality> find(String departmentName, String municipalityName) {
    String dep = Names.key(Objects.requireNonNull(departmentName, "departmentName"));
    String mun = Names.key(Objects.requireNonNull(municipalityName, "municipalityName"));
    for (Municipality m : municipalities()) {
      if (Names.key(m.name()).equals(mun) && Names.key(m.department().name()).equals(dep)) {
        return Optional.of(m);
      }
    }
    return Optional.empty();
  }

  private static String pad(String code, int length) {
    StringBuilder padded = new StringBuilder(code);
    while (padded.length() < length) {
      padded.insert(0, '0');
    }
    return padded.toString();
  }

  /** Loaded once, on first use. */
  private static final class Data {

    static final Data INSTANCE = load();

    final List<Department> departments;
    final Map<String, Department> departmentsByCode;
    final List<Municipality> municipalities;
    final Map<String, Municipality> municipalitiesByCode;
    final Map<String, List<Municipality>> byDepartment;

    private Data(Map<String, Department> departments, List<Municipality> municipalities) {
      this.departmentsByCode = Collections.unmodifiableMap(departments);
      this.departments = List.copyOf(departments.values());
      this.municipalities = List.copyOf(municipalities);
      Map<String, Municipality> byCode = new LinkedHashMap<>();
      Map<String, List<Municipality>> byDep = new LinkedHashMap<>();
      for (Municipality m : municipalities) {
        byCode.put(m.code(), m);
        byDep.computeIfAbsent(m.department().code(), k -> new ArrayList<>()).add(m);
      }
      byDep.replaceAll((k, v) -> List.copyOf(v));
      this.municipalitiesByCode = Collections.unmodifiableMap(byCode);
      this.byDepartment = Collections.unmodifiableMap(byDep);
    }

    private static Data load() {
      InputStream in = Divipola.class.getResourceAsStream(RESOURCE);
      if (in == null) {
        throw new IllegalStateException("Missing resource " + RESOURCE);
      }
      Map<String, Department> departments = new LinkedHashMap<>();
      List<Municipality> municipalities = new ArrayList<>();
      try (BufferedReader reader =
          new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
        String header = reader.readLine();
        if (header == null || !header.startsWith("cod_mpio;")) {
          throw new IllegalStateException("Unexpected header in " + RESOURCE);
        }
        String line;
        while ((line = reader.readLine()) != null) {
          if (line.isBlank()) {
            continue;
          }
          String[] f = line.split(";", -1);
          Department dep = departments.computeIfAbsent(f[1], code -> new Department(code, f[2]));
          municipalities.add(
              new Municipality(
                  f[0], f[3], dep, type(f[4]), Double.parseDouble(f[5]), Double.parseDouble(f[6])));
        }
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
      return new Data(departments, municipalities);
    }

    private static Municipality.Type type(String text) {
      switch (text) {
        case "Municipio":
          return Municipality.Type.MUNICIPALITY;
        case "Área no municipalizada":
          return Municipality.Type.NON_MUNICIPALIZED_AREA;
        case "Isla":
          return Municipality.Type.ISLAND;
        default:
          throw new IllegalStateException("Unknown type in " + RESOURCE + ": " + text);
      }
    }
  }
}
