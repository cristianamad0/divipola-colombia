package io.github.cristianamad0.divipola;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class DivipolaTest {

  @Test
  void countsMatchTheDaneDataset() {
    assertEquals(33, Divipola.departments().size());
    assertEquals(1122, Divipola.municipalities().size());
    assertEquals(
        1103,
        Divipola.municipalities().stream()
            .filter(m -> m.type() == Municipality.Type.MUNICIPALITY)
            .count());
    assertEquals(
        18,
        Divipola.municipalities().stream()
            .filter(m -> m.type() == Municipality.Type.NON_MUNICIPALIZED_AREA)
            .count());
    assertEquals(125, Divipola.municipalitiesOf("05").size());
  }

  @Test
  void codesAreConsistent() {
    for (Municipality m : Divipola.municipalities()) {
      assertEquals(5, m.code().length());
      assertEquals(m.department().code(), m.code().substring(0, 2));
      assertTrue(m.latitude() > -5 && m.latitude() < 14, m.code());
      assertTrue(m.longitude() > -82 && m.longitude() < -66, m.code());
    }
  }

  @Test
  void lookupsByCode() {
    Municipality medellin = Divipola.municipality("05001").orElseThrow();
    assertEquals("MEDELLÍN", medellin.name());
    assertEquals("Medellín", medellin.displayName());
    assertEquals("Antioquia", medellin.department().displayName());
    assertEquals(medellin, Divipola.municipality("5001").orElseThrow());
    assertEquals("Bogotá, D.C.", Divipola.department("11").orElseThrow().displayName());
    assertEquals(
        Municipality.Type.ISLAND, Divipola.municipality("88001").orElseThrow().type());
    assertEquals(Optional.empty(), Divipola.municipality("99999"));
    assertTrue(Divipola.municipalitiesOf("00").isEmpty());
  }

  @Test
  void searchIgnoresAccentsAndCase() {
    assertEquals("11001", Divipola.search("bogota").get(0).code());
    assertEquals("05001", Divipola.search("  MEDELLIN ").get(0).code());
    assertTrue(Divipola.search("carmen").size() > 3);
    assertTrue(Divipola.search(" ,. ").isEmpty());
  }

  @Test
  void findByDepartmentAndName() {
    assertEquals(
        "05148", Divipola.find("antioquia", "el carmen de viboral").orElseThrow().code());
    assertEquals(Optional.empty(), Divipola.find("Cundinamarca", "Medellín"));
  }

  @Test
  void displayNames() {
    assertEquals(
        "El Carmen de Viboral", Divipola.municipality("05148").orElseThrow().displayName());
    assertEquals(
        "Archipiélago de San Andrés, Providencia y Santa Catalina",
        Divipola.department("88").orElseThrow().displayName());
    String some =
        Divipola.municipalitiesOf("95").stream().map(Municipality::displayName).collect(Collectors.joining(", "));
    assertTrue(some.startsWith("San José del Guaviare"), some);
  }
}
