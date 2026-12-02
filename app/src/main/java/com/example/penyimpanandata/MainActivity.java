package com.example.penyimpanandata;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Pengaturan pengaturan;
    private CatatanRepo repo;

    private LinearLayout listCatatan;
    private TextView tvSapaan, tvJumlah, tvKosong;
    private TextInputEditText etCari;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        pengaturan = new Pengaturan(this);
        pengaturan.terapkanTema();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repo = new CatatanRepo(this);

        listCatatan = findViewById(R.id.listCatatan);
        tvSapaan = findViewById(R.id.tvSapaan);
        tvJumlah = findViewById(R.id.tvJumlah);
        tvKosong = findViewById(R.id.tvKosong);
        etCari = findViewById(R.id.etCari);

        findViewById(R.id.fabTambah).setOnClickListener(v ->
                startActivity(new Intent(this, EditorActivity.class)));

        findViewById(R.id.btnPengaturan).setOnClickListener(v ->
                startActivity(new Intent(this, PengaturanActivity.class)));

        etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                muat();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat();
    }

    private void muat() {
        String nama = pengaturan.getNama();
        tvSapaan.setText(nama.isEmpty() ? "Halo! 👋" : "Halo, " + nama + " 👋");

        List<Catatan> semua = repo.semua();
        tvJumlah.setText(semua.size() + " catatan tersimpan");

        String kunci = etCari.getText() == null ? "" : etCari.getText().toString().trim().toLowerCase();

        listCatatan.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int tampil = 0;

        for (Catatan c : semua) {
            if (!kunci.isEmpty()
                    && !c.judul.toLowerCase().contains(kunci)
                    && !c.isi.toLowerCase().contains(kunci)) {
                continue;
            }
            View item = inflater.inflate(R.layout.item_catatan, listCatatan, false);
            ((TextView) item.findViewById(R.id.tvJudul)).setText(c.judul);
            TextView tvIsi = item.findViewById(R.id.tvIsi);
            tvIsi.setText(c.isi);
            tvIsi.setVisibility(c.isi.isEmpty() ? View.GONE : View.VISIBLE);
            ((TextView) item.findViewById(R.id.tvWaktu)).setText(Catatan.formatWaktu(c.waktu));

            final long id = c.id;
            item.setOnClickListener(v -> {
                Intent i = new Intent(this, EditorActivity.class);
                i.putExtra("id", id);
                startActivity(i);
            });
            listCatatan.addView(item);
            tampil++;
        }

        if (tampil == 0) {
            tvKosong.setVisibility(View.VISIBLE);
            tvKosong.setText(semua.isEmpty()
                    ? "Belum ada catatan.\nKetuk \"+ Catatan Baru\" untuk mulai."
                    : "Tidak ada catatan yang cocok.");
        } else {
            tvKosong.setVisibility(View.GONE);
        }
    }
}