package com.example.pocketarcade;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.BundleCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.pocketarcade.databinding.ActivityRandomizadorBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Tela 6 · Randomizador: cadastra itens por categoria e sorteia um deles. */
public class RandomizadorActivity extends AppCompatActivity {

    private static final String TAG = "CicloVida";
    private static final int TAMANHO_MINIMO = 2;
    private static final int COLUNAS_GRADE = 2;

    private static final String ESTADO_ITENS = "itens";
    private static final String ESTADO_GRADE = "modoGrade";
    private static final String ESTADO_SORTEADO = "sorteado";

    private ActivityRandomizadorBinding binding;
    private final Random sorteio = new Random();
    private MediaPlayer somSorteio;

    private ArrayList<ItemSorteio> itens = new ArrayList<>();
    private ItemAdapter adapter;
    private String[] categorias;
    private boolean modoGrade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "RandomizadorActivity.onCreate");

        String apelido = Navegacao.lerApelido(this);
        if (apelido == null) {
            return;
        }

        binding = ActivityRandomizadorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Janela.aplicarMargens(binding.getRoot());

        somSorteio = MediaPlayer.create(this, R.raw.som_sorteio);
        categorias = getResources().getStringArray(R.array.categorias);
        binding.txtJogador.setText(getString(R.string.jogador_atual, apelido));

        ArrayAdapter<CharSequence> opcoes = ArrayAdapter.createFromResource(
                this, R.array.categorias, R.layout.item_spinner);
        opcoes.setDropDownViewResource(R.layout.item_spinner);
        binding.spinnerCategoria.setAdapter(opcoes);

        int indiceSorteado = -1;
        if (savedInstanceState != null) {
            ArrayList<?> salvos = BundleCompat.getSerializable(
                    savedInstanceState, ESTADO_ITENS, ArrayList.class);
            if (salvos != null) {
                for (Object item : salvos) {
                    itens.add((ItemSorteio) item);
                }
            }
            modoGrade = savedInstanceState.getBoolean(ESTADO_GRADE);
            indiceSorteado = savedInstanceState.getInt(ESTADO_SORTEADO, -1);
        } else {
            criarItensIniciais();
        }

        adapter = new ItemAdapter(itens, categorias, this::removerItem);
        binding.recyclerItens.setAdapter(adapter);
        aplicarModoLayout();

        binding.btnAdicionar.setOnClickListener(v -> adicionar());
        binding.edtValor.setOnEditorActionListener((v, acao, evento) -> {
            if (acao == EditorInfo.IME_ACTION_DONE) {
                adicionar();
                return true;
            }
            return false;
        });
        binding.btnSortear.setOnClickListener(v -> sortear());
        binding.btnAlternarLayout.setOnClickListener(v -> alternarLayout());
        binding.rodape.btnVoltarCentral.setOnClickListener(v -> finish());
        binding.rodape.btnEncerrarSessao.setOnClickListener(v ->
                Navegacao.encerrarSessao(this, getString(R.string.modulo_randomizador)));

        if (indiceSorteado >= 0 && indiceSorteado < itens.size()) {
            exibirSorteio(itens.get(indiceSorteado), false);
        }
        atualizarContador();
    }

    /** Três itens iniciais para cada categoria, vindos de strings.xml. */
    private void criarItensIniciais() {
        int[] listas = {
                R.array.itens_filmes, R.array.itens_comidas, R.array.itens_lugares,
                R.array.itens_desafios, R.array.itens_musicas
        };
        for (int categoria = 0; categoria < listas.length; categoria++) {
            for (String texto : getResources().getStringArray(listas[categoria])) {
                itens.add(new ItemSorteio(texto, categoria));
            }
        }
    }

    // ===================== Cadastro e remoção =====================

    private void adicionar() {
        binding.tilValor.setError(null);
        binding.tilValor.setErrorEnabled(false); // remove o espaço reservado à mensagem
        String texto = textoDigitado();
        int categoria = binding.spinnerCategoria.getSelectedItemPosition();

        if (texto.isEmpty()) {
            binding.tilValor.setError(getString(R.string.erro_valor_vazio));
            return;
        }
        if (texto.length() < TAMANHO_MINIMO) {
            binding.tilValor.setError(getString(R.string.erro_valor_curto));
            return;
        }
        for (ItemSorteio existente : itens) {
            if (existente.getCategoria() == categoria
                    && existente.getTexto().equalsIgnoreCase(texto)) {
                binding.tilValor.setError(getString(R.string.erro_valor_duplicado,
                        texto, categorias[categoria]));
                return;
            }
        }

        itens.add(new ItemSorteio(texto, categoria));
        int posicao = itens.size() - 1;
        adapter.notifyItemInserted(posicao);              // atualiza só o novo item
        binding.recyclerItens.smoothScrollToPosition(posicao);

        binding.edtValor.setText("");
        esconderTeclado();
        atualizarContador();
        avisar(getString(R.string.msg_item_adicionado, texto, categorias[categoria]));
    }

    /** Clique longo: remove o item da lista. */
    private void removerItem(ItemSorteio item) {
        int posicao = itens.indexOf(item);
        if (posicao == -1) {
            return;
        }
        if (item == adapter.getDestaque()) {
            adapter.setDestaque(null);
            binding.cardSorteio.setVisibility(View.GONE);
        }
        itens.remove(posicao);
        adapter.notifyItemRemoved(posicao);
        atualizarContador();
        avisar(getString(R.string.msg_item_removido, item.getTexto()));
    }

    // ===================== Sorteio =====================

    /** Sorteia apenas entre os itens da categoria selecionada no Spinner. */
    private void sortear() {
        int categoria = binding.spinnerCategoria.getSelectedItemPosition();
        List<ItemSorteio> candidatos = new ArrayList<>();
        for (ItemSorteio item : itens) {
            if (item.getCategoria() == categoria) {
                candidatos.add(item);
            }
        }
        if (candidatos.isEmpty()) {
            avisar(getString(R.string.msg_sorteio_vazio, categorias[categoria]));
            return;
        }

        ItemSorteio escolhido = candidatos.get(sorteio.nextInt(candidatos.size()));
        exibirSorteio(escolhido, true);
        Sons.tocar(somSorteio);
        binding.recyclerItens.smoothScrollToPosition(itens.indexOf(escolhido));
    }

    private void exibirSorteio(ItemSorteio item, boolean animar) {
        adapter.setDestaque(item);
        binding.txtRotuloSorteio.setText(getString(R.string.resultado_sorteio,
                categorias[item.getCategoria()]));
        binding.txtItemSorteado.setText(item.getTexto());
        binding.cardSorteio.setVisibility(View.VISIBLE);

        if (animar) {
            // O cartão gira de leve e cresce até o lugar (550 ms)
            binding.cardSorteio.setScaleX(0.6f);
            binding.cardSorteio.setScaleY(0.6f);
            binding.cardSorteio.setRotation(-8f);
            binding.cardSorteio.setAlpha(0f);
            binding.cardSorteio.animate()
                    .scaleX(1f).scaleY(1f).rotation(0f).alpha(1f)
                    .setDuration(550)
                    .setInterpolator(new OvershootInterpolator(1.6f))
                    .start();
        }
    }

    // ===================== Lista e grade =====================

    private void alternarLayout() {
        modoGrade = !modoGrade;
        aplicarModoLayout();
        binding.recyclerItens.setAlpha(0f);
        binding.recyclerItens.animate().alpha(1f).setDuration(300).start();
    }

    /** Alterna entre LinearLayoutManager (lista) e GridLayoutManager (grade). */
    private void aplicarModoLayout() {
        if (modoGrade) {
            binding.recyclerItens.setLayoutManager(new GridLayoutManager(this, COLUNAS_GRADE));
            binding.btnAlternarLayout.setText(R.string.btn_ver_lista);
            binding.btnAlternarLayout.setIconResource(R.drawable.ic_lista);
        } else {
            binding.recyclerItens.setLayoutManager(new LinearLayoutManager(this));
            binding.btnAlternarLayout.setText(R.string.btn_ver_grade);
            binding.btnAlternarLayout.setIconResource(R.drawable.ic_grade);
        }
    }

    // ===================== Utilitários =====================

    private void atualizarContador() {
        binding.txtContadorItens.setText(getResources().getQuantityString(
                R.plurals.qtd_itens, itens.size(), itens.size()));
    }

    private void avisar(String mensagem) {
        Snackbar.make(binding.getRoot(), mensagem, Snackbar.LENGTH_SHORT)
                .setAnchorView(binding.rodape.getRoot())
                .show();
    }

    private String textoDigitado() {
        Editable texto = binding.edtValor.getText();
        return texto == null ? "" : texto.toString().trim();
    }

    private void esconderTeclado() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.getRoot().getWindowToken(), 0);
        }
    }

    // ===================== Estado e ciclo de vida =====================

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(ESTADO_ITENS, itens);
        outState.putBoolean(ESTADO_GRADE, modoGrade);
        outState.putInt(ESTADO_SORTEADO, adapter == null ? -1 : itens.indexOf(adapter.getDestaque()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "RandomizadorActivity.onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sons.pausar(somSorteio);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "RandomizadorActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Sons.liberar(somSorteio);
        Log.d(TAG, "RandomizadorActivity.onDestroy");
    }
}
