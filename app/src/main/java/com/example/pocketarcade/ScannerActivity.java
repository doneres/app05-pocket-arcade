package com.example.pocketarcade;

import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.pocketarcade.databinding.ActivityScannerBinding;

/** Tela 3 · Scanner de Mensagens: cinco medidas sobre um texto. */
public class ScannerActivity extends AppCompatActivity {

    private static final String TAG = "CicloVida";
    private static final int TAMANHO_MINIMO = 3;
    private static final String ESTADO_ANALISADO = "analisado";

    private ActivityScannerBinding binding;
    private boolean analisado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "ScannerActivity.onCreate");

        String apelido = Navegacao.lerApelido(this);
        if (apelido == null) {
            return;
        }

        binding = ActivityScannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Janela.aplicarMargens(binding.getRoot());

        binding.txtJogador.setText(getString(R.string.jogador_atual, apelido));
        binding.btnAnalisar.setOnClickListener(v -> analisar(true));
        binding.btnLimpar.setOnClickListener(v -> limpar());
        binding.rodape.btnVoltarCentral.setOnClickListener(v -> finish());
        binding.rodape.btnEncerrarSessao.setOnClickListener(v ->
                Navegacao.encerrarSessao(this, getString(R.string.modulo_scanner)));
    }

    /** Após girar a tela, o texto do campo já foi restaurado: refaz a análise sem animar. */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState.getBoolean(ESTADO_ANALISADO)) {
            analisar(false);
        }
    }

    private void analisar(boolean animar) {
        binding.tilMensagem.setError(null);
        String texto = textoDigitado();

        if (texto.isEmpty()) {
            mostrarErro(getString(R.string.erro_mensagem_vazia));
            return;
        }
        if (AnaliseTexto.contarSemEspacos(texto) < TAMANHO_MINIMO) {
            mostrarErro(getString(R.string.erro_mensagem_curta));
            return;
        }

        AnaliseTexto analise = AnaliseTexto.analisar(texto);
        binding.txtCaracteres.setText(String.valueOf(analise.caracteresSemEspacos));
        binding.txtPalavras.setText(String.valueOf(analise.palavras));
        binding.txtVogais.setText(String.valueOf(analise.vogais));
        binding.txtInvertido.setText(analise.invertido);
        binding.txtPalindromo.setText(analise.palindromo
                ? R.string.palindromo_sim : R.string.palindromo_nao);
        binding.txtPalindromo.setTextColor(ContextCompat.getColor(this,
                analise.palindromo ? R.color.neon_verde : R.color.texto));

        analisado = true;
        esconderTeclado();
        binding.cardResultadoScanner.setVisibility(View.VISIBLE);
        if (animar) {
            // Painel de resultado sobe e aparece (ViewPropertyAnimator, 450 ms)
            binding.cardResultadoScanner.setAlpha(0f);
            binding.cardResultadoScanner.setTranslationY(60f);
            binding.cardResultadoScanner.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(450)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void limpar() {
        binding.edtMensagem.setText("");
        binding.tilMensagem.setError(null);
        binding.cardResultadoScanner.setVisibility(View.GONE);
        analisado = false;
        binding.edtMensagem.requestFocus();
        Toast.makeText(this, R.string.msg_scanner_limpo, Toast.LENGTH_SHORT).show();
    }

    private void mostrarErro(String mensagem) {
        binding.tilMensagem.setError(mensagem);
        binding.edtMensagem.requestFocus();
        binding.cardResultadoScanner.setVisibility(View.GONE);
        analisado = false;
    }

    private String textoDigitado() {
        Editable texto = binding.edtMensagem.getText();
        return texto == null ? "" : texto.toString().trim();
    }

    private void esconderTeclado() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.getRoot().getWindowToken(), 0);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(ESTADO_ANALISADO, analisado);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "ScannerActivity.onResume");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "ScannerActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ScannerActivity.onDestroy");
    }
}
