package com.example.pocketarcade;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.CycleInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.pocketarcade.databinding.ActivityArenaBinding;
import com.google.android.material.button.MaterialButton;

import java.util.Random;

/** Tela 4 · Arena PPT: Pedra, Papel e Tesoura contra a CPU, melhor de três. */
public class ArenaActivity extends AppCompatActivity {

    private static final String TAG = "CicloVida";
    private static final int VITORIAS_PARA_VENCER = 2;

    private static final String ESTADO_PONTOS_JOGADOR = "pontosJogador";
    private static final String ESTADO_PONTOS_CPU = "pontosCpu";
    private static final String ESTADO_JOGADA_JOGADOR = "jogadaJogador";
    private static final String ESTADO_JOGADA_CPU = "jogadaCpu";
    private static final String ESTADO_TEXTO_RODADA = "textoRodada";
    private static final String ESTADO_COR_RODADA = "corRodada";

    private ActivityArenaBinding binding;
    private final Random sorteio = new Random();

    // MediaPlayers criados uma única vez em onCreate() e reutilizados a cada rodada
    private MediaPlayer somVitoria;
    private MediaPlayer somDerrota;
    private MediaPlayer somEmpate;

    private int pontosJogador;
    private int pontosCpu;
    private Jogada jogadaJogador;
    private Jogada jogadaCpu;
    private String textoRodada;
    @ColorRes
    private int corRodada = R.color.texto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "ArenaActivity.onCreate");

        String apelido = Navegacao.lerApelido(this);
        if (apelido == null) {
            return;
        }

        binding = ActivityArenaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Janela.aplicarMargens(binding.getRoot());

        somVitoria = MediaPlayer.create(this, R.raw.som_vitoria);
        somDerrota = MediaPlayer.create(this, R.raw.som_derrota);
        somEmpate = MediaPlayer.create(this, R.raw.som_empate);

        binding.txtJogador.setText(getString(R.string.jogador_atual, apelido));
        binding.txtNomeJogador.setText(apelido);

        configurarBotaoJogada(binding.btnPedra, Jogada.PEDRA);
        configurarBotaoJogada(binding.btnPapel, Jogada.PAPEL);
        configurarBotaoJogada(binding.btnTesoura, Jogada.TESOURA);

        binding.btnNovaPartidaArena.setOnClickListener(v -> novaPartida());
        binding.rodape.btnVoltarCentral.setOnClickListener(v -> finish());
        binding.rodape.btnEncerrarSessao.setOnClickListener(v ->
                Navegacao.encerrarSessao(this, getString(R.string.modulo_arena)));

        if (savedInstanceState != null) {
            restaurar(savedInstanceState);
        } else {
            atualizarPlacar();
        }
    }

    private void configurarBotaoJogada(MaterialButton botao, Jogada jogada) {
        botao.setIconTint(null); // mantém as cores originais da imagem
        botao.setOnClickListener(v -> jogar(jogada));
    }

    // ===================== Regras =====================

    private void jogar(Jogada escolha) {
        if (partidaEncerrada()) {
            Toast.makeText(this, R.string.msg_partida_encerrada, Toast.LENGTH_SHORT).show();
            return;
        }

        jogadaJogador = escolha;
        jogadaCpu = Jogada.values()[sorteio.nextInt(Jogada.values().length)];
        mostrarJogadas(true);

        MediaPlayer som;
        if (jogadaJogador == jogadaCpu) {
            textoRodada = getString(R.string.rodada_empate, nome(jogadaJogador));
            corRodada = R.color.neon_amarelo;
            som = somEmpate;
        } else if (jogadaJogador.venceDe(jogadaCpu)) {
            pontosJogador++;
            textoRodada = getString(R.string.rodada_vitoria, nome(jogadaJogador), nome(jogadaCpu));
            corRodada = R.color.neon_verde;
            som = somVitoria;
        } else {
            pontosCpu++;
            textoRodada = getString(R.string.rodada_derrota, nome(jogadaCpu), nome(jogadaJogador));
            corRodada = R.color.neon_vermelho;
            som = somDerrota;
        }

        mostrarRodada(true);
        atualizarPlacar();
        pulsar(binding.txtPlacar);
        Sons.tocar(som);

        if (partidaEncerrada()) {
            mostrarResultadoFinal(true);
        }
    }

    private boolean partidaEncerrada() {
        return pontosJogador >= VITORIAS_PARA_VENCER || pontosCpu >= VITORIAS_PARA_VENCER;
    }

    private void novaPartida() {
        pontosJogador = 0;
        pontosCpu = 0;
        jogadaJogador = null;
        jogadaCpu = null;
        textoRodada = null;
        corRodada = R.color.texto;

        binding.imgJogadaJogador.setImageResource(R.drawable.img_interrogacao);
        binding.imgJogadaCpu.setImageResource(R.drawable.img_interrogacao);
        binding.txtResultadoRodada.setText(R.string.aguardando_jogada);
        binding.txtResultadoRodada.setTextColor(ContextCompat.getColor(this, R.color.texto));
        binding.txtResultadoFinal.setVisibility(View.GONE);
        habilitarJogadas(true);
        atualizarPlacar();
        pulsar(binding.txtPlacar);
    }

    // ===================== Tela e animações =====================

    private void mostrarJogadas(boolean animar) {
        binding.imgJogadaJogador.setImageResource(
                jogadaJogador == null ? R.drawable.img_interrogacao : jogadaJogador.imagem);
        binding.imgJogadaCpu.setImageResource(
                jogadaCpu == null ? R.drawable.img_interrogacao : jogadaCpu.imagem);
        if (animar) {
            entrarGirando(binding.imgJogadaJogador, -1);
            entrarGirando(binding.imgJogadaCpu, 1);
        }
    }

    /** As jogadas surgem pequenas e giradas e "pulam" para o lugar (500 ms). */
    private void entrarGirando(View view, int lado) {
        view.setScaleX(0.3f);
        view.setScaleY(0.3f);
        view.setAlpha(0f);
        view.setRotation(45f * lado);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .rotation(0f)
                .setDuration(500)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    private void mostrarRodada(boolean animar) {
        if (textoRodada == null) {
            return;
        }
        binding.txtResultadoRodada.setText(textoRodada);
        binding.txtResultadoRodada.setTextColor(ContextCompat.getColor(this, corRodada));
        if (animar) {
            binding.txtResultadoRodada.setAlpha(0f);
            binding.txtResultadoRodada.setTranslationY(30f);
            binding.txtResultadoRodada.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void mostrarResultadoFinal(boolean animar) {
        boolean venceu = pontosJogador > pontosCpu;
        binding.txtResultadoFinal.setText(venceu
                ? getString(R.string.partida_vitoria, pontosJogador, pontosCpu)
                : getString(R.string.partida_derrota, pontosCpu, pontosJogador));
        binding.txtResultadoFinal.setTextColor(ContextCompat.getColor(this,
                venceu ? R.color.neon_verde : R.color.neon_vermelho));
        binding.txtResultadoFinal.setVisibility(View.VISIBLE);
        habilitarJogadas(false);

        if (!animar) {
            return;
        }
        if (venceu) {
            binding.txtResultadoFinal.setScaleX(0.5f);
            binding.txtResultadoFinal.setScaleY(0.5f);
            binding.txtResultadoFinal.setAlpha(0f);
            binding.txtResultadoFinal.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(600)
                    .setInterpolator(new OvershootInterpolator(2f))
                    .start();
        } else {
            binding.txtResultadoFinal.setTranslationX(0f);
            binding.txtResultadoFinal.animate()
                    .translationX(20f)
                    .setDuration(500)
                    .setInterpolator(new CycleInterpolator(3))
                    .start();
        }
    }

    private void habilitarJogadas(boolean habilitar) {
        for (MaterialButton botao : new MaterialButton[]{
                binding.btnPedra, binding.btnPapel, binding.btnTesoura}) {
            botao.setEnabled(habilitar);
            botao.setAlpha(habilitar ? 1f : 0.4f);
        }
    }

    private void atualizarPlacar() {
        binding.txtPlacar.setText(getString(R.string.placar, pontosJogador, pontosCpu));
    }

    /** O placar cresce e volta ao tamanho normal (350 ms). */
    private void pulsar(View view) {
        view.setScaleX(1.35f);
        view.setScaleY(1.35f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(350)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    private String nome(Jogada jogada) {
        return getString(jogada.nome);
    }

    // ===================== Estado (girar a tela) =====================

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ESTADO_PONTOS_JOGADOR, pontosJogador);
        outState.putInt(ESTADO_PONTOS_CPU, pontosCpu);
        outState.putInt(ESTADO_JOGADA_JOGADOR, jogadaJogador == null ? -1 : jogadaJogador.ordinal());
        outState.putInt(ESTADO_JOGADA_CPU, jogadaCpu == null ? -1 : jogadaCpu.ordinal());
        outState.putString(ESTADO_TEXTO_RODADA, textoRodada);
        outState.putInt(ESTADO_COR_RODADA, corRodada);
    }

    private void restaurar(Bundle estado) {
        pontosJogador = estado.getInt(ESTADO_PONTOS_JOGADOR);
        pontosCpu = estado.getInt(ESTADO_PONTOS_CPU);
        int jogador = estado.getInt(ESTADO_JOGADA_JOGADOR, -1);
        int cpu = estado.getInt(ESTADO_JOGADA_CPU, -1);
        jogadaJogador = jogador < 0 ? null : Jogada.values()[jogador];
        jogadaCpu = cpu < 0 ? null : Jogada.values()[cpu];
        textoRodada = estado.getString(ESTADO_TEXTO_RODADA);
        corRodada = estado.getInt(ESTADO_COR_RODADA, R.color.texto);

        mostrarJogadas(false);
        mostrarRodada(false);
        atualizarPlacar();
        if (partidaEncerrada()) {
            mostrarResultadoFinal(false);
        }
    }

    // ===================== Ciclo de vida =====================

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "ArenaActivity.onResume");
    }

    /** Ao sair da tela, os sons são pausados (sem stop()). */
    @Override
    protected void onPause() {
        super.onPause();
        Sons.pausar(somVitoria);
        Sons.pausar(somDerrota);
        Sons.pausar(somEmpate);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "ArenaActivity.onStop");
    }

    /** release() libera os recursos e leva cada player ao estado End. */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        Sons.liberar(somVitoria);
        Sons.liberar(somDerrota);
        Sons.liberar(somEmpate);
        Log.d(TAG, "ArenaActivity.onDestroy");
    }
}
