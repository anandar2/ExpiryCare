package com.example.expirycare.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.expirycare.R
import com.example.expirycare.databinding.ItemRiwayatBinding
import com.example.expirycare.model.RiwayatProduk
import java.io.File

class RiwayatAdapter(
    private var data: List<RiwayatProduk> = emptyList(),
    private val onItemClick: (RiwayatProduk) -> Unit = {}
) : RecyclerView.Adapter<RiwayatAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemRiwayatBinding) : RecyclerView.ViewHolder(binding.root)

    fun setData(baru: List<RiwayatProduk>) {
        data = baru
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRiwayatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val r = data[position]
        val b = holder.binding
        val ctx = b.root.context

        b.tvNama.text = r.namaProduk
        b.tvKeterangan.text = r.keterangan ?: ""
        b.tvTanggal.text = r.tanggal

        val digunakan = r.jenis == "DIGUNAKAN"
        b.tvJenis.text = if (digunakan) "Digunakan" else "Dibuang"
        b.tvJenis.background = GradientDrawable().apply {
            cornerRadius = 40f
            setColor(
                ContextCompat.getColor(
                    ctx, if (digunakan) R.color.status_aman else R.color.status_hampir
                )
            )
        }

        val adaFoto = r.fotoProduk != null && File(r.fotoProduk).exists()
        if (adaFoto) {
            b.ivFoto.scaleType = ImageView.ScaleType.CENTER_CROP
            Glide.with(ctx).load(r.fotoProduk).centerCrop().into(b.ivFoto)
        } else {
            Glide.with(ctx).clear(b.ivFoto)
            b.ivFoto.scaleType = ImageView.ScaleType.CENTER
            b.ivFoto.setImageResource(R.drawable.ic_field_produk)
        }

        b.root.setOnClickListener { onItemClick(r) }
    }
}