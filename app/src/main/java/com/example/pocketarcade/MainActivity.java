package com.example.pocketarcade;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.view.animation.CycleInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pocketarcade.databinding.ActivityMainBinding;

/** Tela 1 · Apresentação: identifica o jogador e abre a Central de Desafios. */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CicloVida";
    private static final String ESTADO_ULTIMO_MODULO = "ultimoModulo";

    private ActivityMainBinding binding;
    private String ultimoModulo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Log.d(TAG, "MainActivity.onCreate");

        Janela.aplicarMargens(binding.getRoot());

        binding.btnEntrar.setOnClickListener(v -> entrar());
        binding.edtApelido.setOnEditorActionListener((v, acao, evento) -> {
            if (acao == EditorInfo.IME_ACTION_GO) {
                entrar();
                return true;
            }
            return false;
        });

        if (savedInstanceState != null) {
            ultimoModulo = savedInstanceState.getString(ESTADO_ULTIMO_MODULO);
            if (ultimoModulo != null) {
                binding.txtUltimoModulo.setText(getString(R.string.sessao_encerrada, ultimoModulo));
                binding.txtUltimoModulo.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * Chamado quando um desafio encerra a sessão com CLEAR_TOP | SINGLE_TOP:
     * esta mesma instância é reaproveitada e recebe o módulo usado por último.
     */
    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        Log.d(TAG, "MainActivity.onNewIntent");

        String modulo = intent.getStringExtra(Extras.MODULO);
        if (modulo != null && !modulo.trim().isEmpty()) {
            ultimoModulo = modulo;
            mostrarUltimoModulo();
        }
    }

    private void mostrarUltimoModulo() {
        binding.txtUltimoModulo.setText(getString(R.string.sessao_encerrada, ultimoModulo));
        binding.txtUltimoModulo.setVisibility(View.VISIBLE);
        binding.txtUltimoModulo.setAlpha(0f);
        binding.txtUltimoModulo.setTranslationY(24f);
        binding.txtUltimoModulo.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(450)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void entrar() {
        binding.tilApelido.setError(null);
        String apelido = textoDoApelido();

        if (!Extras.apelidoValido(apelido)) {
            binding.tilApelido.setError(getString(R.string.erro_apelido));
            binding.edtApelido.requestFocus();
            tremer(binding.tilApelido);
            return;
        }

        // ViewPropertyAnimator: o botão "afunda" e volta; ao terminar, abre a Central.
        binding.btnEntrar.setEnabled(false);
        binding.btnEntrar.animate()
                .scaleX(0.92f)
                .scaleY(0.92f)
                .setDuration(150)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.btnEntrar.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(200)
                                .setListener(null)
                                .start();
                        Navegacao.abrir(MainActivity.this, CentralActivity.class, apelido);
                    }
                })
                .start();
    }

    /** Microanimação de erro: o campo balança para os lados (400 ms). */
    private void tremer(View view) {
        view.setTranslationX(0f);
        view.animate()
                .translationX(18f)
                .setInterpolator(new CycleInterpolator(3))
                .setDuration(400)
                .start();
    }

    private String textoDoApelido() {
        Editable texto = binding.edtApelido.getText();
        return texto == null ? "" : texto.toString().trim();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ESTADO_ULTIMO_MODULO, ultimoModulo);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "MainActivity.onResume");
        binding.btnEntrar.setEnabled(true);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "MainActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "MainActivity.onDestroy");
    }
}
