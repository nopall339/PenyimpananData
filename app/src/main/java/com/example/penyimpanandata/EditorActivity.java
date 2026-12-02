package com.example.penyimpanandata;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

public class EditorActivity extends AppCompatActivity {

    private Pengaturan pengaturan;
    private CatatanRepo repo;
    private long id = 0; // 0 = catatan baru

    private TextInputEditText etJudul, etIsi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        pengaturan = new Pengaturan(this);
        pengaturan.terapkanTema();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        repo = new CatatanRepo(this);

        etJudul = findViewById(R.id.etJudul);
        etIsi = findViewById(R.id.etIsi);
        TextView tvHalaman = findViewById(R.id.tvHalaman);
        TextView tvInfo = findViewById(R.id.tvInfo);
        View btnHapus = findViewById(R.id.btnHapus);

        findViewById(R.id.btnKembali).setOnClickListener(v -> finish());
        findViewById(R.id.btnSimpan).setOnClickListener(v -> simpan());
        findViewById(R.id.btnBagikan).setOnClickListener(v -> bagikan());
        btnHapus.setOnClickListener(v -> konfirmasiHapus());

        id = getIntent().getLongExtra("id", 0);

        if (id != 0) {
            Catatan c = repo.baca(id);
            if (c == null) {
                finish();
                return;
            }
            etJudul.setText(c.judul);
            etIsi.setText(c.isi);
            tvHalaman.setText("Edit Catatan");
            tvInfo.setText("Terakhir diubah: " + Catatan.formatWaktu(c.waktu));
        } else {
            tvHalaman.setText("Catatan Baru");
            btnHapus.setVisibility(View.GONE);

            // Pulihkan draft dari SharedPreferences
            String dj = pengaturan.getDraftJudul();
            String di = pengaturan.getDraftIsi();
            if (!dj.isEmpty() || !di.isEmpty()) {
                etJudul.setText(dj);
                etIsi.setText(di);
                tvInfo.setText("Draft sebelumnya dipulihkan");
            }
        }
    }

    // Simpan draft di onPause() (hanya untuk catatan baru yang belum disimpan)
    @Override
    protected void onPause() {
        super.onPause();
        if (id == 0) {
            pengaturan.simpanDraft(ambil(etJudul), ambil(etIsi));
        }
    }

    private String ambil(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    private void simpan() {
        String judul = ambil(etJudul).trim();
        String isi = ambil(etIsi).trim();

        if (judul.isEmpty() && isi.isEmpty()) {
            Toast.makeText(this, "Catatan masih kosong", Toast.LENGTH_SHORT).show();
            return;
        }
        if (judul.isEmpty()) {
            judul = "Tanpa judul";
        }

        long idBaru = (id == 0) ? System.currentTimeMillis() : id;
        try {
            repo.simpan(idBaru, judul, isi);
            id = idBaru;
            pengaturan.hapusDraft();
            Toast.makeText(this, "Catatan tersimpan", Toast.LENGTH_SHORT).show();
            finish();
        } catch (IOException e) {
            Toast.makeText(this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void bagikan() {
        String judul = ambil(etJudul).trim();
        String isi = ambil(etIsi).trim();
        if (judul.isEmpty() && isi.isEmpty()) {
            Toast.makeText(this, "Tidak ada yang dibagikan", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, judul);
        i.putExtra(Intent.EXTRA_TEXT, judul + "\n\n" + isi);
        startActivity(Intent.createChooser(i, "Bagikan catatan"));
    }

    private void konfirmasiHapus() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus catatan?")
                .setMessage("Catatan ini akan dihapus permanen.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (d, w) -> {
                    repo.hapus(id);
                    Toast.makeText(this, "Catatan dihapus", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}