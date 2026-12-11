package com.example.pocketarcade;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pocketarcade.databinding.ItemSorteioBinding;

import java.util.List;

/** Adapter do Randomizador: cria as views dos itens e entrega os dados ao ViewHolder. */
public class ItemAdapter extends RecyclerView.Adapter<ItemViewHolder> {

    /** Clique longo em um item (usado para removê-lo). */
    public interface OnItemLongClickListener {
        void onItemLongClick(ItemSorteio item);
    }

    private final List<ItemSorteio> itens;
    private final String[] categorias;
    private final OnItemLongClickListener longClickListener;
    private ItemSorteio destaque; // último item sorteado, com borda amarela

    public ItemAdapter(List<ItemSorteio> itens, String[] categorias,
                       OnItemLongClickListener longClickListener) {
        this.itens = itens;
        this.categorias = categorias;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSorteioBinding binding = ItemSorteioBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        ItemSorteio item = itens.get(position);
        holder.bind(item, categorias[item.getCategoria()], item == destaque, longClickListener);
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    public ItemSorteio getDestaque() {
        return destaque;
    }

    /** Troca o item destacado e atualiza só os dois cartões envolvidos. */
    public void setDestaque(ItemSorteio novo) {
        int anterior = itens.indexOf(destaque);
        destaque = novo;
        if (anterior >= 0) {
            notifyItemChanged(anterior);
        }
        int atual = itens.indexOf(novo);
        if (atual >= 0) {
            notifyItemChanged(atual);
        }
    }
}
