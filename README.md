# divipola-colombia

[![CI](https://github.com/cristianamad0/divipola-colombia/actions/workflows/ci.yml/badge.svg)](https://github.com/cristianamad0/divipola-colombia/actions/workflows/ci.yml) [![Maven Central](https://img.shields.io/maven-central/v/io.github.cristianamad0/divipola-colombia)](https://central.sonatype.com/artifact/io.github.cristianamad0/divipola-colombia) [![Javadoc](https://www.javadoc.io/badge/io.github.cristianamad0/divipola-colombia.svg)](https://www.javadoc.io/doc/io.github.cristianamad0/divipola-colombia) [![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18334/badge)](https://www.bestpractices.dev/projects/18334)

Departamentos y municipios de Colombia con sus **códigos DANE (DIVIPOLA)** para Java 17+, **sin dependencias**. Sirve para los típicos selectores de departamento → municipio, validar códigos en formularios y reportes, o buscar un municipio por nombre sin preocuparse por tildes.

- 33 departamentos (incluido Bogotá, D.C.) y 1.122 unidades: 1.103 municipios, 18 áreas no municipalizadas y la isla de San Andrés.
- Coordenadas de cada cabecera.
- Búsqueda sin importar mayúsculas, tildes ni puntuación ("bogota" encuentra "BOGOTÁ, D.C.").
- Nombre oficial ("EL CARMEN DE VIBORAL") y nombre para mostrar ("El Carmen de Viboral").

## Instalación

```xml
<dependency>
  <groupId>io.github.cristianamad0</groupId>
  <artifactId>divipola-colombia</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle: `implementation("io.github.cristianamad0:divipola-colombia:0.1.0")`

## Uso

```java
Municipality medellin = Divipola.municipality("05001").orElseThrow();
medellin.displayName();                 // "Medellín"
medellin.department().displayName();    // "Antioquia"
medellin.latitude();                    // 6.246631

// Selector departamento → municipio
for (Department d : Divipola.departments()) { /* "05" Antioquia, "08" Atlántico, ... */ }
List<Municipality> deAntioquia = Divipola.municipalitiesOf("05");   // 125

// Buscar por nombre
Divipola.search("bogota");                               // [Bogotá, D.C.]
Divipola.find("antioquia", "el carmen de viboral");      // 05148
```

## Datos

Los datos vienen del conjunto oficial del DANE **"DIVIPOLA- Códigos municipios"** publicado en [datos.gov.co](https://www.datos.gov.co/d/gdxc-w37w), con filas actualizadas el 24 de enero de 2025. Están en `src/main/resources/io/github/cristianamad0/divipola/divipola.csv` sin cambios, salvo que las coordenadas usan punto decimal.

Cuando el DANE actualice la DIVIPOLA (por ejemplo, si se crea un municipio), se publicará una versión nueva. Si notas una diferencia, abre un issue.

## Licencias

- **Código:** [MIT](LICENSE).
- **Datos** (`divipola.csv`): DANE, bajo [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Si redistribuyes los datos, cita al DANE y comparte bajo la misma licencia. Mira [NOTICE](NOTICE).

## Seguridad

[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/cristianamad0/divipola-colombia/badge)](https://scorecard.dev/viewer/?uri=github.com/cristianamad0/divipola-colombia)

Cada semana y en cada cambio a `main`, [OpenSSF Scorecard](https://scorecard.dev) revisa las prácticas de seguridad del repositorio: permisos de los workflows, acciones fijadas, dependencias al día y política de seguridad, entre otras. El detalle queda en la pestaña *Security* de GitHub.

Además, [CodeQL](https://codeql.github.com) revisa el código y los workflows en cada pull request, las acciones están fijadas por SHA y [SECURITY.md](SECURITY.md) explica cómo reportar una vulnerabilidad.

## Contribuir

Mira [CONTRIBUTING.md](CONTRIBUTING.md). Ideas: centros poblados, códigos postales, municipios vecinos o distancias entre municipios.

---

## English

Departments and municipalities of Colombia with their DANE (DIVIPOLA) codes for Java 17+, with no dependencies: 33 departments and 1,122 territorial units with coordinates, accent-insensitive search and display names. Code under MIT; the data file comes from DANE under CC BY-SA 4.0.
