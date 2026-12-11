package com.example.pocketarcade;

import android.content.Context;
import android.content.res.ColorStateList;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pocketarcade.databinding.ItemSorteioBinding;

import java.util.Locale;

/** Guarda as views de um item para que a RecyclerView possa reutilizá-las. */
public class ItemViewHolder extends RecyclerView.ViewHolder {

    /** Uma cor neon por categoria, na mesma ordem do array "categorias". */
    private static final int[] CORES_CATEGORIAS = {
            R.color.neon_ciano, R.color.neon_laranja, R.color.neon_verde,
            R.color.neon_magenta, R.color.neon_amarelo
    };

    private final ItemSorteioBinding binding;

    public ItemViewHolder(@NonNull ItemSorteioBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    public void bind(ItemSorteio item, String nomeCategoria, boolean destacado,
                     ItemAdapter.OnItemLongClickListener longClickListener) {
        Context contexto = binding.getRoot().getContext();
        int cor = ContextCompat.getColor(contexto,
                CORES_CATEGORIAS[item.getCategoria() % CORES_CATEGORIAS.length]);

        binding.txtItem.setText(item.getTexto());
        binding.txtCategoriaItem.setText(nomeCategoria.toUpperCase(Locale.getDefault()));
        binding.txtCategoriaItem.setTextColor(cor);

        binding.cardItem.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(contexto,
                destacado ? R.color.neon_amarelo : R.color.borda)));
        binding.cardItem.setCardBackgroundColor(ContextCompat.getColor(contexto,
                destacado ? R.color.superficie_alta : R.color.superficie));

        binding.cardItem.setOnLongClickListener(v -> {
            longClickListener.onItemLongClick(item);
            return true;
        });
    }
}
