package io.github.cristianamad0.divipola;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

/** Name helpers: display capitalization and accent-insensitive matching. */
final class Names {

  private static final Locale SPANISH = Locale.forLanguageTag("es-CO");
  private static final Set<String> LOWERCASE_WORDS =
      Set.of("de", "del", "la", "las", "los", "el", "y", "e", "en");

  private Names() {}

  /** "EL CARMEN DE VIBORAL" → "El Carmen de Viboral"; "BOGOTÁ, D.C." → "Bogotá, D.C.". */
  static String display(String upper) {
    String[] words = upper.toLowerCase(SPANISH).split(" ", -1);
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < words.length; i++) {
      String word = words[i];
      if (i > 0) {
        out.append(' ');
      }
      if (word.isEmpty()) {
        continue;
      }
      if (word.equals("d.c.")) {
        out.append("D.C.");
      } else if (i > 0 && LOWERCASE_WORDS.contains(word)) {
        out.append(word);
      } else {
        out.append(capitalizeParts(word));
      }
    }
    return out.toString();
  }

  /** Capitalizes each part of a word joined by "-" or "(". */
  private static String capitalizeParts(String word) {
    StringBuilder out = new StringBuilder(word.length());
    boolean start = true;
    for (int i = 0; i < word.length(); i++) {
      char c = word.charAt(i);
      out.append(start ? Character.toUpperCase(c) : c);
      start = c == '-' || c == '(' || c == '/';
    }
    return out.toString();
  }

  /** Lowercase, without accents or punctuation, single spaces: "Bogotá, D.C." → "bogota dc". */
  static String key(String text) {
    String noAccents =
        Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    return noAccents
        .toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9ñ ]", "")
        .replaceAll("\\s+", " ")
        .trim();
  }
}
