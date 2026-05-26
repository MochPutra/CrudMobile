package com.example.crudmahasiswasqlite

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : ComponentActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerViewMahasiswa: RecyclerView
    private lateinit var adapter: MahasiswaAdapter
    private var listMahasiswa = mutableListOf<Mahasiswa>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        val edtId = findViewById<EditText>(R.id.edtId)
        val edtNama = findViewById<EditText>(R.id.edtNama)
        val edtNim = findViewById<EditText>(R.id.edtNim)
        val edtProdi = findViewById<EditText>(R.id.edtProdi)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtSearch = findViewById<EditText>(R.id.edtSearch)

        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnHapus = findViewById<Button>(R.id.btnHapus)
        val btnReset = findViewById<Button>(R.id.btnReset)

        recyclerViewMahasiswa = findViewById(R.id.recyclerViewMahasiswa)
        recyclerViewMahasiswa.layoutManager = LinearLayoutManager(this)
        
        adapter = MahasiswaAdapter(listMahasiswa) { mahasiswa ->
            // Saat item diklik, isi form
            edtId.setText(mahasiswa.id.toString())
            edtNama.setText(mahasiswa.nama)
            edtNim.setText(mahasiswa.nim)
            edtProdi.setText(mahasiswa.prodi)
            edtEmail.setText(mahasiswa.email)
        }
        recyclerViewMahasiswa.adapter = adapter

        btnSimpan.setOnClickListener {
            val nama = edtNama.text.toString().trim()
            val nim = edtNim.text.toString().trim()
            val prodi = edtProdi.text.toString().trim()
            val email = edtEmail.text.toString().trim()

            if (nama.isEmpty() || nim.isEmpty() || prodi.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
            } else {
                val hasil = dbHelper.insertMahasiswa(
                    Mahasiswa(nama = nama, nim = nim, prodi = prodi, email = email)
                )
                if (hasil > 0) {
                    Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
                    tampilkanData()
                    resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
                } else {
                    Toast.makeText(this, "Gagal simpan (NIM mungkin sudah ada)", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnUpdate.setOnClickListener {
            val idText = edtId.text.toString().trim()
            val nama = edtNama.text.toString().trim()
            val nim = edtNim.text.toString().trim()
            val prodi = edtProdi.text.toString().trim()
            val email = edtEmail.text.toString().trim()

            if (idText.isEmpty() || nama.isEmpty() || nim.isEmpty() || prodi.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Pilih data & isi semua field", Toast.LENGTH_SHORT).show()
            } else {
                val hasil = dbHelper.updateMahasiswa(
                    Mahasiswa(id = idText.toInt(), nama = nama, nim = nim, prodi = prodi, email = email)
                )
                if (hasil > 0) {
                    Toast.makeText(this, "Data diperbarui", Toast.LENGTH_SHORT).show()
                    tampilkanData()
                    resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
                } else {
                    Toast.makeText(this, "Gagal update data", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnHapus.setOnClickListener {
            val idText = edtId.text.toString().trim()
            if (idText.isEmpty()) {
                Toast.makeText(this, "Pilih data yang akan dihapus", Toast.LENGTH_SHORT).show()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Konfirmasi")
                    .setMessage("Apakah Anda yakin ingin menghapus data ini?")
                    .setPositiveButton("Ya") { _, _ ->
                        val hasil = dbHelper.deleteMahasiswa(idText.toInt())
                        if (hasil > 0) {
                            Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show()
                            tampilkanData()
                            resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
                        }
                    }
                    .setNegativeButton("Tidak", null)
                    .show()
            }
        }

        btnReset.setOnClickListener {
            resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
        }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                listMahasiswa = dbHelper.searchMahasiswa(query)
                adapter.updateData(listMahasiswa)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        tampilkanData()
    }

    private fun tampilkanData() {
        listMahasiswa = dbHelper.getAllMahasiswa()
        adapter.updateData(listMahasiswa)
    }

    private fun resetForm(vararg editTexts: EditText) {
        editTexts.forEach { it.text.clear() }
    }
}
