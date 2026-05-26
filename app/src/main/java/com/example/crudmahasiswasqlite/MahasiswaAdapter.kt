package com.example.crudmahasiswasqlite

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MahasiswaAdapter(
    private var listMahasiswa: MutableList<Mahasiswa>,
    private val onItemClick: (Mahasiswa) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.MahasiswaViewHolder>() {

    class MahasiswaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNama: TextView = view.findViewById(R.id.txtNama)
        val txtNim: TextView = view.findViewById(R.id.txtNim)
        val txtProdiEmail: TextView = view.findViewById(R.id.txtProdiEmail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MahasiswaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mahasiswa, parent, false)
        return MahasiswaViewHolder(view)
    }

    override fun onBindViewHolder(holder: MahasiswaViewHolder, position: Int) {
        val mahasiswa = listMahasiswa[position]
        holder.txtNama.text = mahasiswa.nama
        holder.txtNim.text = mahasiswa.nim
        holder.txtProdiEmail.text = "${mahasiswa.prodi} | ${mahasiswa.email}"

        holder.itemView.setOnClickListener {
            onItemClick(mahasiswa)
        }
    }

    override fun getItemCount(): Int = listMahasiswa.size

    fun updateData(newList: MutableList<Mahasiswa>) {
        listMahasiswa = newList
        notifyDataSetChanged()
    }
}
