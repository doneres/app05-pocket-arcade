package com.example.pocketarcade;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

/** As três jogadas da Arena e a regra de quem vence quem. */
public enum Jogada {
    PEDRA(R.string.jogada_pedra, R.drawable.img_pedra),
    PAPEL(R.string.jogada_papel, R.drawable.img_papel),
    TESOURA(R.string.jogada_tesoura, R.drawable.ic_tesoura);

    @StringRes
    public final int nome;
    @DrawableRes
    public final int imagem;

    Jogada(@StringRes int nome, @DrawableRes int imagem) {
        this.nome = nome;
        this.imagem = imagem;
    }

    /** Pedra quebra tesoura, tesoura corta papel, papel embrulha pedra. */
    public boolean venceDe(Jogada outra) {
        return (this == PEDRA && outra == TESOURA)
                || (this == TESOURA && outra == PAPEL)
                || (this == PAPEL && outra == PEDRA);
    }
}
