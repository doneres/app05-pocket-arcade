package com.example.pocketarcade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Regras do Cofre: gera o código e avalia cada palpite (lógica inspirada no TERMO). */
public final class CodigoSecreto {

    public static final int TAMANHO = 4;
    public static final int MAX_TENTATIVAS = 8;

    public static final int AUSENTE = 0;    // cinza: o dígito não existe no código
    public static final int DESLOCADO = 1;  // amarelo: existe, mas em outra posição
    public static final int CERTO = 2;      // verde: dígito certo na posição certa

    private CodigoSecreto() {
    }

    /** Embaralha 0 a 9 e pega os quatro primeiros: nunca há dígitos repetidos. */
    public static String gerar(Random sorteio) {
        List<Character> digitos = new ArrayList<>();
        for (char c = '0'; c <= '9'; c++) {
            digitos.add(c);
        }
        Collections.shuffle(digitos, sorteio);
        StringBuilder codigo = new StringBuilder();
        for (int i = 0; i < TAMANHO; i++) {
            codigo.append(digitos.get(i));
        }
        return codigo.toString();
    }

    public static boolean temDigitoRepetido(String palpite) {
        Set<Character> vistos = new HashSet<>();
        for (char c : palpite.toCharArray()) {
            if (!vistos.add(c)) {
                return true;
            }
        }
        return false;
    }

    /** Ex.: código 4271, palpite 4219 → [CERTO, CERTO, DESLOCADO, AUSENTE]. */
    public static int[] avaliar(String codigo, String palpite) {
        int[] pistas = new int[TAMANHO];
        for (int i = 0; i < TAMANHO; i++) {
            char digito = palpite.charAt(i);
            if (codigo.charAt(i) == digito) {
                pistas[i] = CERTO;
            } else if (codigo.indexOf(digito) >= 0) {
                pistas[i] = DESLOCADO;
            } else {
                pistas[i] = AUSENTE;
            }
        }
        return pistas;
    }

    public static int contar(int[] pistas, int tipo) {
        int total = 0;
        for (int pista : pistas) {
            if (pista == tipo) {
                total++;
            }
        }
        return total;
    }
}
