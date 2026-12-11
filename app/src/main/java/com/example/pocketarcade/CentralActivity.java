package com.example.pocketarcade;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pocketarcade.databinding.ActivityCentralBinding;

/** Tela 2 · Central de Desafios: menu rolável com os quatro painéis. */
public class CentralActivity extends AppCompatActivity {

    private static final String TAG = "CicloVida";

    private ActivityCentralBinding binding;
    private String apelido;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "CentralActivity.onCreate");

        apelido = Navegacao.lerApelido(this);
        if (apelido == null) {
            return; // apelido inválido: a tela já foi fechada com finish()
        }

        binding = ActivityCentralBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Janela.aplicarMargens(binding.getRoot());

        binding.txtSaudacao.setText(getString(R.string.saudacao, apelido));

        binding.btnAbrirScanner.setOnClickListener(v ->
                Navegacao.abrir(this, ScannerActivity.class, apelido));
        binding.btnAbrirArena.setOnClickListener(v ->
                Navegacao.abrir(this, ArenaActivity.class, apelido));
        binding.btnAbrirCofre.setOnClickListener(v ->
                Navegacao.abrir(this, CofreActivity.class, apelido));
        binding.btnAbrirRandomizador.setOnClickListener(v ->
                Navegacao.abrir(this, RandomizadorActivity.class, apelido));
        binding.btnEncerrarSessaoCentral.setOnClickListener(v ->
                Navegacao.encerrarSessao(this, getString(R.string.modulo_central)));

        if (savedInstanceState == null) {
            animarEntrada();
        }
    }

    /** Animação XML (res/anim/entrada_painel.xml): os painéis entram um após o outro. */
    private void animarEntrada() {
        View[] paineis = {
                binding.cardScanner, binding.cardArena, binding.cardCofre,
                binding.cardRandomizador, binding.cardRegras
        };
        for (int i = 0; i < paineis.length; i++) {
            Animation entrada = AnimationUtils.loadAnimation(this, R.anim.entrada_painel);
            entrada.setStartOffset(i * 90L);
            paineis[i].startAnimation(entrada);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "CentralActivity.onResume");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "CentralActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "CentralActivity.onDestroy");
    }
}
