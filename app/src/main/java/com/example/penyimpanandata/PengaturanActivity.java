package com.example.penyimpanandata;

import android.os.Bundle;
import android.text.format.Formatter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.IOException;

public class PengaturanActivity extends AppCompatActivity {

    private Pengaturan pengaturan;
    private CatatanRepo repo;
    private TextView tvInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        pengaturan = new Pengaturan(this);
        pengaturan.terapkanTema();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengaturan);

        repo = new CatatanRepo(this);

        TextInputEditText etNama = findViewById(R.id.etNama);
        MaterialSwitch switchGelap = findViewById(R.id.switchGelap);
        tvInfo = findViewById(R.id.tvInfo);

        findViewById(R.id.btnKembali).setOnClickListener(v -> finish());

        // SharedPreferences: nama
        etNama.setText(pengaturan.getNama());
        findViewById(R.id.btnSimpanNama).setOnClickListener(v -> {
            String nama = etNama.getText() == null ? "" : etNama.getText().toString().trim();
            pengaturan.setNama(nama);
            Toast.makeText(this, "Nama disimpan", Toast.LENGTH_SHORT).show();
        });

        // SharedPreferences: mode gelap
        switchGelap.setChecked(pengaturan.isGelap());
        switchGelap.setOnCheckedChangeListener((btn, dicentang) -> {
            pengaturan.setGelap(dicentang);
            pengaturan.terapkanTema();
        });

        // Penyimpanan eksternal: backup
        findViewById(R.id.btnBackup).setOnClickListener(v -> {
            try {
                int n = repo.backup();
                Toast.makeText(this, n + " catatan dicadangkan", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(this, "Backup gagal: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            perbaruiInfo();
        });

        // Penyimpanan eksternal: pulihkan
        findViewById(R.id.btnPulihkan).setOnClickListener(v -> {
            try {
                int n = repo.pulihkan();
                Toast.makeText(this, n + " catatan dipulihkan", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(this, "Pulihkan gagal: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            perbaruiInfo();
        });

        perbaruiInfo();
    }

    private void perbaruiInfo() {
        File backup = repo.folderBackup();
        String info = "Catatan (internal): " + repo.jumlahInternal() + " file\n"
                + repo.folderInternal().getAbsolutePath()
                + "\n\nBackup (eksternal): " + repo.jumlahBackup() + " file\n"
                + (backup == null ? "(penyimpanan eksternal tidak tersedia)" : backup.getAbsolutePath())
                + "\n\nRuang kosong internal: "
                + Formatter.formatFileSize(this, getFilesDir().getFreeSpace());
        if (backup != null) {
            info += "\nRuang kosong eksternal: "
                    + Formatter.formatFileSize(this, backup.getFreeSpace());
        }
        tvInfo.setText(info);
    }
}