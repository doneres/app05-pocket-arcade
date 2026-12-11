package com.example.pocketarcade;

import android.content.res.ColorStateList;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.view.animation.CycleInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.pocketarcade.databinding.ActivityCofreBinding;
import com.example.pocketarcade.databinding.ItemTentativaBinding;

import java.util.ArrayList;
import java.util.Random;

/** Tela 5 · Cofre do Código Secreto: quatro dígitos diferentes em até oito tentativas. */
public class CofreActivity extends AppCompatActivity {

    private static final String TAG = "CicloVida";

    private static final String ESTADO_CODIGO = "codigo";
    private static final String ESTADO_TENTATIVAS = "tentativas";
    private static final String ESTADO_INICIO = "inicio";
    private static final String ESTADO_FIM = "fim";

    private ActivityCofreBinding binding;
    private final Random sorteio = new Random();

    private MediaPlayer somAberto;
    private MediaPlayer somBloqueado;

    private String codigo;
    private ArrayList<String> tentativas = new ArrayList<>();
    private long inicio; // System.currentTimeMillis() no início da partida
    private long fim;    // e no fim: o tempo é só a diferença, sem atualização contínua
    private TextView[] celulasCodigo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "CofreActivity.onCreate");

        String apelido = Navegacao.lerApelido(this);
        if (apelido == null) {
            return;
        }

        binding = ActivityCofreBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Janela.aplicarMargens(binding.getRoot());

        somAberto = MediaPlayer.create(this, R.raw.som_cofre_aberto);
        somBloqueado = MediaPlayer.create(this, R.raw.som_derrota);

        binding.txtJogador.setText(getString(R.string.jogador_atual, apelido));
        celulasCodigo = new TextView[]{
                binding.txtCodigo1, binding.txtCodigo2, binding.txtCodigo3, binding.txtCodigo4};

        binding.btnTentar.setOnClickListener(v -> tentar());
        binding.edtPalpite.setOnEditorActionListener((v, acao, evento) -> {
            if (acao == EditorInfo.IME_ACTION_DONE) {
                tentar();
                return true;
            }
            return false;
        });
        binding.btnNovaPartidaCofre.setOnClickListener(v -> novaPartida());
        binding.rodape.btnVoltarCentral.setOnClickListener(v -> finish());
        binding.rodape.btnEncerrarSessao.setOnClickListener(v ->
                Navegacao.encerrarSessao(this, getString(R.string.modulo_cofre)));

        if (savedInstanceState != null) {
            restaurar(savedInstanceState);
        } else {
            novaPartida();
        }
    }

    // ===================== Partida =====================

    private void novaPartida() {
        codigo = CodigoSecreto.gerar(sorteio);
        tentativas.clear();
        inicio = System.currentTimeMillis();
        fim = 0;
        Log.d(TAG, "Cofre: novo código gerado");

        binding.containerHistorico.removeAllViews();
        binding.txtHistoricoVazio.setVisibility(View.VISIBLE);
        binding.cardConclusao.setVisibility(View.GONE);
        binding.tilPalpite.setError(null);
        binding.edtPalpite.setText("");
        ocultarCodigo();
        habilitarEntrada(true);
        atualizarContador();
    }

    private boolean encerrada() {
        return fim > 0;
    }

    private void tentar() {
        if (encerrada()) {
            return;
        }
        binding.tilPalpite.setError(null);
        String palpite = textoDoPalpite();

        // Validação: não vazio, exatamente quatro números, sem dígitos repetidos
        if (palpite.isEmpty()) {
            recusar(R.string.erro_palpite_vazio);
            return;
        }
        if (!palpite.matches("\\d{" + CodigoSecreto.TAMANHO + "}")) {
            recusar(R.string.erro_palpite_tamanho);
            return;
        }
        if (CodigoSecreto.temDigitoRepetido(palpite)) {
            recusar(R.string.erro_palpite_repetido);
            return;
        }

        tentativas.add(palpite);
        adicionarLinha(palpite, tentativas.size(), true);
        binding.edtPalpite.setText("");
        atualizarContador();

        if (palpite.equals(codigo)) {
            concluir(true);
        } else if (tentativas.size() >= CodigoSecreto.MAX_TENTATIVAS) {
            concluir(false);
        }
    }

    private void recusar(int mensagem) {
        binding.tilPalpite.setError(getString(mensagem));
        binding.tilPalpite.setTranslationX(0f);
        binding.tilPalpite.animate()
                .translationX(16f)
                .setDuration(400)
                .setInterpolator(new CycleInterpolator(3))
                .start();
    }

    private void concluir(boolean animar) {
        boolean venceu = !tentativas.isEmpty()
                && tentativas.get(tentativas.size() - 1).equals(codigo);
        if (fim == 0) {
            fim = System.currentTimeMillis();
        }

        revelarCodigo(venceu);
        habilitarEntrada(false);
        esconderTeclado();
        atualizarContador();

        int usadas = tentativas.size();
        String qtd = getResources().getQuantityString(R.plurals.qtd_tentativas, usadas, usadas);
        String tempo = formatarTempo(fim - inicio);
        binding.txtTituloConclusao.setText(venceu ? R.string.cofre_aberto : R.string.cofre_bloqueado);
        binding.txtTituloConclusao.setTextColor(cor(venceu ? R.color.neon_verde : R.color.neon_vermelho));
        binding.txtDetalheConclusao.setText(venceu
                ? getString(R.string.detalhe_vitoria, codigo, qtd, tempo)
                : getString(R.string.detalhe_derrota, codigo, qtd, tempo));
        binding.cardConclusao.setStrokeColor(cor(venceu ? R.color.neon_verde : R.color.neon_vermelho));
        binding.cardConclusao.setVisibility(View.VISIBLE);

        if (!animar) {
            return;
        }
        if (venceu) {
            // Sucesso: o cartão "salta" para a tela e os dígitos pulsam
            binding.cardConclusao.setScaleX(0.6f);
            binding.cardConclusao.setScaleY(0.6f);
            binding.cardConclusao.setAlpha(0f);
            binding.cardConclusao.animate()
                    .scaleX(1f).scaleY(1f).alpha(1f)
                    .setDuration(600)
                    .setInterpolator(new OvershootInterpolator(2f))
                    .start();
            for (TextView celula : celulasCodigo) {
                celula.setScaleX(1.4f);
                celula.setScaleY(1.4f);
                celula.animate().scaleX(1f).scaleY(1f).setDuration(500)
                        .setInterpolator(new OvershootInterpolator()).start();
            }
            Sons.tocar(somAberto);
        } else {
            // Fracasso: o cofre e o cartão tremem
            binding.cardConclusao.setAlpha(0f);
            binding.cardConclusao.animate().alpha(1f).setDuration(300)
                    .setInterpolator(new DecelerateInterpolator()).start();
            binding.cardCofre.setTranslationX(0f);
            binding.cardCofre.animate()
                    .translationX(22f)
                    .setDuration(600)
                    .setInterpolator(new CycleInterpolator(4))
                    .start();
            Sons.tocar(somBloqueado);
        }
    }

    // ===================== Histórico =====================

    /** Cria uma linha do histórico com as cores das pistas (lógica inspirada no TERMO). */
    private void adicionarLinha(String palpite, int numero, boolean animar) {
        ItemTentativaBinding linha = ItemTentativaBinding.inflate(
                getLayoutInflater(), binding.containerHistorico, false);
        int[] pistas = CodigoSecreto.avaliar(codigo, palpite);
        TextView[] digitos = {linha.txtDigito1, linha.txtDigito2, linha.txtDigito3, linha.txtDigito4};

        for (int i = 0; i < digitos.length; i++) {
            digitos[i].setText(String.valueOf(palpite.charAt(i)));
            ViewCompat.setBackgroundTintList(digitos[i],
                    ColorStateList.valueOf(cor(corDaPista(pistas[i]))));
        }
        linha.txtNumeroTentativa.setText(getString(R.string.numero_tentativa, numero));
        linha.txtResumoTentativa.setText(getString(R.string.resumo_tentativa,
                CodigoSecreto.contar(pistas, CodigoSecreto.CERTO),
                CodigoSecreto.contar(pistas, CodigoSecreto.DESLOCADO)));

        binding.containerHistorico.addView(linha.getRoot());
        binding.txtHistoricoVazio.setVisibility(View.GONE);

        if (animar) {
            View raiz = linha.getRoot();
            raiz.setAlpha(0f);
            raiz.setTranslationX(-60f);
            raiz.animate().alpha(1f).translationX(0f).setDuration(350)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    @ColorRes
    private int corDaPista(int pista) {
        if (pista == CodigoSecreto.CERTO) {
            return R.color.pista_certa;
        }
        if (pista == CodigoSecreto.DESLOCADO) {
            return R.color.pista_deslocada;
        }
        return R.color.pista_ausente;
    }

    // ===================== Tela =====================

    private void ocultarCodigo() {
        for (TextView celula : celulasCodigo) {
            celula.setText(R.string.digito_oculto);
            celula.setBackgroundResource(R.drawable.bg_celula_vazia);
            ViewCompat.setBackgroundTintList(celula, null);
            celula.setTextColor(cor(R.color.texto));
        }
    }

    private void revelarCodigo(boolean venceu) {
        for (int i = 0; i < celulasCodigo.length; i++) {
            celulasCodigo[i].setText(String.valueOf(codigo.charAt(i)));
            celulasCodigo[i].setBackgroundResource(R.drawable.bg_celula);
            ViewCompat.setBackgroundTintList(celulasCodigo[i], ColorStateList.valueOf(
                    cor(venceu ? R.color.pista_certa : R.color.neon_vermelho)));
            celulasCodigo[i].setTextColor(cor(R.color.texto_pista));
        }
    }

    private void atualizarContador() {
        int atual = encerrada() ? tentativas.size()
                : Math.min(tentativas.size() + 1, CodigoSecreto.MAX_TENTATIVAS);
        binding.txtTentativas.setText(getString(R.string.tentativas_usadas,
                atual, CodigoSecreto.MAX_TENTATIVAS));
    }

    private void habilitarEntrada(boolean habilitar) {
        binding.edtPalpite.setEnabled(habilitar);
        binding.btnTentar.setEnabled(habilitar);
        binding.linhaPalpite.setAlpha(habilitar ? 1f : 0.4f);
    }

    private String formatarTempo(long milissegundos) {
        long segundos = milissegundos / 1000;
        if (segundos < 60) {
            return getString(R.string.tempo_segundos, (int) segundos);
        }
        return getString(R.string.tempo_minutos, (int) (segundos / 60), (int) (segundos % 60));
    }

    private int cor(@ColorRes int id) {
        return ContextCompat.getColor(this, id);
    }

    private String textoDoPalpite() {
        Editable texto = binding.edtPalpite.getText();
        return texto == null ? "" : texto.toString().trim();
    }

    private void esconderTeclado() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.getRoot().getWindowToken(), 0);
        }
    }

    // ===================== Estado (girar a tela) =====================

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ESTADO_CODIGO, codigo);
        outState.putStringArrayList(ESTADO_TENTATIVAS, tentativas);
        outState.putLong(ESTADO_INICIO, inicio);
        outState.putLong(ESTADO_FIM, fim);
    }

    private void restaurar(Bundle estado) {
        codigo = estado.getString(ESTADO_CODIGO);
        ArrayList<String> salvas = estado.getStringArrayList(ESTADO_TENTATIVAS);
        tentativas = salvas == null ? new ArrayList<>() : salvas;
        inicio = estado.getLong(ESTADO_INICIO);
        fim = estado.getLong(ESTADO_FIM);

        ocultarCodigo();
        for (int i = 0; i < tentativas.size(); i++) {
            adicionarLinha(tentativas.get(i), i + 1, false);
        }
        atualizarContador();
        if (encerrada()) {
            concluir(false);
        }
    }

    // ===================== Ciclo de vida =====================

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "CofreActivity.onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sons.pausar(somAberto);
        Sons.pausar(somBloqueado);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "CofreActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Sons.liberar(somAberto);
        Sons.liberar(somBloqueado);
        Log.d(TAG, "CofreActivity.onDestroy");
    }
}
