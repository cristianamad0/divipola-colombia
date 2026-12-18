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

## Promesas y cómo se comprueban

Solo aparece aquí lo que una prueba o el build revisa. Las pruebas de propiedades generan miles de casos al azar con una semilla fija, así que si una falla, el mensaje trae el caso y se repite igual.

| Promesa | Cómo se comprueba |
| --- | --- |
| Cada municipio tiene un código único de 5 cifras que empieza por el de su departamento, y buscarlo por código devuelve ese mismo municipio | `PropiedadesTest` lo revisa en todos los municipios, no en una muestra. |
| Cada departamento tiene municipios, y la suma por departamento da el total | `PropiedadesTest`, en todos los departamentos. |
| Las coordenadas caen dentro de un rectángulo que contiene a Colombia | `PropiedadesTest`, en todos los municipios (latitud de −5 a 14, longitud de −82 a −66). |
| `search` y `find` ignoran mayúsculas y tildes | `PropiedadesTest` busca cada municipio con mayúsculas, minúsculas y tildes cambiadas al azar. |
| Funciona en Java 17 y 21 | CI compila y corre todas las pruebas en ambas versiones en cada cambio. |
| La cobertura no baja | JaCoCo mide líneas y ramas cubiertas; el build falla si quedan por debajo del piso fijado en `pom.xml`. La cifra de cada ejecución aparece en el resumen del job de CI. |
| Los casos conocidos dan el resultado esperado | 6 pruebas de ejemplo con valores escritos a mano. |

No cubren: las pruebas no comparan los datos con la publicación del DANE; vienen de la fuente que indica la sección Datos.

## Seguridad

[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/cristianamad0/divipola-colombia/badge)](https://scorecard.dev/viewer/?uri=github.com/cristianamad0/divipola-colombia)

Cada semana y en cada cambio a `main`, [OpenSSF Scorecard](https://scorecard.dev) revisa las prácticas de seguridad del repositorio: permisos de los workflows, acciones fijadas, dependencias al día y política de seguridad, entre otras. El detalle queda en la pestaña *Security* de GitHub.

Además, [CodeQL](https://codeql.github.com) revisa el código y los workflows en cada pull request, las acciones están fijadas por SHA y [SECURITY.md](SECURITY.md) explica cómo reportar una vulnerabilidad.

## Contribuir

Mira [CONTRIBUTING.md](CONTRIBUTING.md). Ideas: centros poblados, códigos postales, municipios vecinos o distancias entre municipios.

---

## English

Departments and municipalities of Colombia with their DANE (DIVIPOLA) codes for Java 17+, with no dependencies: 33 departments and 1,122 territorial units with coordinates, accent-insensitive search and display names. Code under MIT; the data file comes from DANE under CC BY-SA 4.0.

What is tested: property-based tests over thousands of random inputs (fixed seed, so any failure can be replayed), plus example tests; CI on Java 17 and 21; a JaCoCo line and branch coverage floor that fails the build if coverage drops. Details in the Spanish table above.
