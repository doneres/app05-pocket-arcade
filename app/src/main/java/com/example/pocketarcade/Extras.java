package com.example.pocketarcade;

/** Chaves dos extras trocados entre as Activities e a regra do apelido. */
public final class Extras {

    public static final String APELIDO = "com.example.pocketarcade.APELIDO";
    public static final String MODULO = "com.example.pocketarcade.MODULO";

    public static final int TAMANHO_MINIMO_APELIDO = 3;

    private Extras() {
    }

    public static boolean apelidoValido(String apelido) {
        return apelido != null && apelido.trim().length() >= TAMANHO_MINIMO_APELIDO;
    }
}
