package com.example.pocketarcade;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

/** Navegação comum aos desafios: abrir com Intent explícita e encerrar a sessão. */
public final class Navegacao {

    private Navegacao() {
    }

    /** Abre uma Activity levando o apelido do jogador. */
    public static void abrir(Activity origem, Class<? extends Activity> destino, String apelido) {
        Intent intent = new Intent(origem, destino);
        intent.putExtra(Extras.APELIDO, apelido);
        origem.startActivity(intent);
    }

    /**
     * Lê e valida o apelido recebido. Se for inválido, avisa e fecha a tela,
     * devolvendo null para quem chamou interromper o onCreate().
     */
    public static String lerApelido(Activity destino) {
        String apelido = destino.getIntent().getStringExtra(Extras.APELIDO);
        if (!Extras.apelidoValido(apelido)) {
            Toast.makeText(destino, R.string.erro_jogador_invalido, Toast.LENGTH_LONG).show();
            destino.finish();
            return null;
        }
        return apelido.trim();
    }

    /**
     * Volta à Tela 1 sem criar uma nova instância dela: CLEAR_TOP fecha tudo o que
     * está acima, e SINGLE_TOP entrega o Intent em onNewIntent() da tela existente.
     */
    public static void encerrarSessao(Activity origem, String modulo) {
        Intent intent = new Intent(origem, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(Extras.MODULO, modulo);
        origem.startActivity(intent);
    }
}
