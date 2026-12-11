package com.example.pocketarcade;

import java.text.Normalizer;
import java.util.Locale;

/** Resultado das cinco medidas do Scanner de Mensagens. */
public final class AnaliseTexto {

    public final int caracteresSemEspacos;
    public final int palavras;
    public final int vogais;
    public final String invertido;
    public final boolean palindromo;

    private AnaliseTexto(int caracteresSemEspacos, int palavras, int vogais,
                         String invertido, boolean palindromo) {
        this.caracteresSemEspacos = caracteresSemEspacos;
        this.palavras = palavras;
        this.vogais = vogais;
        this.invertido = invertido;
        this.palindromo = palindromo;
    }

    public static AnaliseTexto analisar(String texto) {
        String limpo = texto.trim();
        return new AnaliseTexto(
                contarSemEspacos(limpo),
                contarPalavras(limpo),
                contarVogais(limpo),
                new StringBuilder(limpo).reverse().toString(),
                ehPalindromo(limpo));
    }

    public static int contarSemEspacos(String texto) {
        int total = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isWhitespace(texto.charAt(i))) {
                total++;
            }
        }
        return total;
    }

    private static int contarPalavras(String texto) {
        return texto.isEmpty() ? 0 : texto.split("\\s+").length;
    }

    /** Conta a, e, i, o, u, inclusive com acento (á, ê, õ…). */
    private static int contarVogais(String texto) {
        int total = 0;
        for (char c : semAcentos(texto).toLowerCase(Locale.ROOT).toCharArray()) {
            if ("aeiou".indexOf(c) >= 0) {
                total++;
            }
        }
        return total;
    }

    /** Compara só letras e números, ignorando espaços, maiúsculas, acentos e pontuação. */
    private static boolean ehPalindromo(String texto) {
        String base = semAcentos(texto).toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
        if (base.isEmpty()) {
            return false;
        }
        return base.equals(new StringBuilder(base).reverse().toString());
    }

    private static String semAcentos(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
