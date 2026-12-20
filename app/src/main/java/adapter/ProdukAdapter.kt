package com.example.expirycare.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.expirycare.R
import com.example.expirycare.databinding.ItemProdukBinding
import com.example.expirycare.model.Produk
import com.example.expirycare.utils.StatusProduk
import com.example.expirycare.utils.StatusUtil

class ProdukAdapter(
    private var data: List<Produk> = emptyList(),
    private val onItemClick: (Produk) -> Unit = {}
) : RecyclerView.Adapter<ProdukAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemProdukBinding) : RecyclerView.ViewHolder(binding.root)

    fun setData(baru: List<Produk>) {
        data = baru
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProdukBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = data[position]
        val b = holder.binding
        val ctx = b.root.context

        b.tvNama.text = "${p.namaProduk} (${p.jumlah})"
        b.tvKategori.text = p.namaKategori
        b.tvTanggal.text = "${p.tanggalKedaluwarsa} • ${StatusUtil.teksSisa(p.tanggalKedaluwarsa)}"
        b.root.setOnClickListener { onItemClick(p) }

        val status = StatusUtil.hitungStatus(p.tanggalKedaluwarsa)
        val warna = when (status) {
            StatusProduk.AMAN -> R.color.status_aman
            StatusProduk.HAMPIR -> R.color.status_hampir
            StatusProduk.KEDALUWARSA -> R.color.status_kedaluwarsa
        }
        b.tvStatus.text = status.label
        b.tvStatus.background = GradientDrawable().apply {
            cornerRadius = 40f
            setColor(ContextCompat.getColor(ctx, warna))
        }

        if (p.fotoProduk != null) {
            Glide.with(ctx).load(p.fotoProduk).centerCrop().into(b.ivFoto)
        } else {
            b.ivFoto.setImageDrawable(null)
        }
    }
}