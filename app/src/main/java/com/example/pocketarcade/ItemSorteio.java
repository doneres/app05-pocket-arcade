package com.example.pocketarcade;

import java.io.Serializable;

/** Item do Randomizador: um texto e a posição da sua categoria no array "categorias". */
public class ItemSorteio implements Serializable {

    private final String texto;
    private final int categoria;

    public ItemSorteio(String texto, int categoria) {
        this.texto = texto;
        this.categoria = categoria;
    }

    public String getTexto() {
        return texto;
    }

    public int getCategoria() {
        return categoria;
    }
}
