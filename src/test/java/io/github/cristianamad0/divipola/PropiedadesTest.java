package io.github.cristianamad0.divipola;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de propiedades: las reglas se revisan sobre todos los municipios y departamentos, y la
 * búsqueda con nombres escritos de formas al azar (mayúsculas y tildes), con una semilla fija.
 */
class PropiedadesTest {

  private static final long SEMILLA = 20261218L;

  @Test
  void cadaCodigoLlevaAlMismoMunicipioYASuDepartamento() {
    Set<String> codigos = new HashSet<>();
    for (Municipality m : Divipola.municipalities()) {
      assertTrue(codigos.add(m.code()), () -> "código repetido " + m.code());
      assertTrue(m.code().matches("\\d{5}"), () -> "código de 5 cifras: " + m.code());
      assertTrue(m.code().startsWith(m.department().code()), () -> m.code() + " en " + m.department());
      assertEquals(m, Divipola.municipality(m.code()).orElse(null), () -> m.code());
      assertEquals(m.department(), Divipola.department(m.department().code()).orElse(null), () -> m.code());
      assertTrue(Divipola.municipalitiesOf(m.department().code()).contains(m), () -> m.code());
      assertTrue(m.latitude() >= -5 && m.latitude() <= 14, () -> "latitud de " + m.code());
      assertTrue(m.longitude() >= -82 && m.longitude() <= -66, () -> "longitud de " + m.code());
    }
  }

  @Test
  void cadaDepartamentoTieneMunicipiosYCodigoDeDosCifras() {
    int total = 0;
    for (Department d : Divipola.departments()) {
      assertTrue(d.code().matches("\\d{2}"), () -> "código " + d.code());
      List<Municipality> suyos = Divipola.municipalitiesOf(d.code());
      assertTrue(!suyos.isEmpty(), () -> d + " sin municipios");
      total += suyos.size();
    }
    assertEquals(Divipola.municipalities().size(), total, "la suma por departamento");
  }

  @Test
  void laBusquedaYFindIgnoranMayusculasYTildes() {
    SplittableRandom azar = new SplittableRandom(SEMILLA);
    for (Municipality m : Divipola.municipalities()) {
      String escrito = deformar(m.name(), azar);
      assertTrue(Divipola.search(escrito).contains(m), () -> "'" + escrito + "' no encontró " + m.code());
      String depto = deformar(m.department().name(), azar);
      List<Municipality> mismoNombre = Divipola.municipalitiesOf(m.department().code()).stream()
          .filter(otro -> sinTildes(otro.name()).equals(sinTildes(m.name())))
          .toList();
      if (mismoNombre.size() == 1) {
        assertEquals(m, Divipola.find(depto, escrito).orElse(null), () -> depto + " / " + escrito);
      }
    }
  }

  /** Cambia al azar mayúsculas, minúsculas y tildes, que la búsqueda debe ignorar. */
  private static String deformar(String nombre, SplittableRandom azar) {
    String base = azar.nextBoolean() ? sinTildes(nombre) : nombre;
    StringBuilder resultado = new StringBuilder();
    for (char c : base.toCharArray()) {
      resultado.append(azar.nextBoolean() ? Character.toUpperCase(c) : Character.toLowerCase(c));
    }
    return resultado.toString();
  }

  private static String sinTildes(String texto) {
    return Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT);
  }
}
