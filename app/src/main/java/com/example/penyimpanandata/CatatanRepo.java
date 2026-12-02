package com.example.penyimpanandata;

import android.content.Context;
import android.os.Environment;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CatatanRepo {

    private final Context ctx;

    public CatatanRepo(Context context) {
        this.ctx = context.getApplicationContext();
    }

    // ===== Penyimpanan INTERNAL: catatan disimpan sebagai file di getFilesDir() =====

    public File folderInternal() {
        File dir = new File(ctx.getFilesDir(), "catatan");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public List<Catatan> semua() {
        List<Catatan> hasil = new ArrayList<>();
        for (File f : daftarTxt(folderInternal())) {
            Catatan c = dariFile(f);
            if (c != null) {
                hasil.add(c);
            }
        }
        Collections.sort(hasil, (a, b) -> Long.compare(b.waktu, a.waktu));
        return hasil;
    }

    public Catatan baca(long id) {
        File f = new File(folderInternal(), id + ".txt");
        return f.exists() ? dariFile(f) : null;
    }

    public void simpan(long id, String judul, String isi) throws IOException {
        File f = new File(folderInternal(), id + ".txt");
        String teks = judul.replace("\n", " ") + "\n" + isi;
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(teks.getBytes(StandardCharsets.UTF_8));
        }
    }

    public void hapus(long id) {
        new File(folderInternal(), id + ".txt").delete();
    }

    public int jumlahInternal() {
        return daftarTxt(folderInternal()).length;
    }

    // ===== Penyimpanan EKSTERNAL: backup dan pulihkan =====

    public boolean eksternalTersedia() {
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    public File folderBackup() {
        if (!eksternalTersedia()) {
            return null;
        }
        File base = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (base == null) {
            return null;
        }
        File dir = new File(base, "BackupCatatan");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public int jumlahBackup() {
        File dir = folderBackup();
        return dir == null ? 0 : daftarTxt(dir).length;
    }

    public int backup() throws IOException {
        File tujuan = folderBackup();
        if (tujuan == null) {
            throw new IOException("Penyimpanan eksternal tidak tersedia");
        }
        int jumlah = 0;
        for (File f : daftarTxt(folderInternal())) {
            salin(f, new File(tujuan, f.getName()));
            jumlah++;
        }
        return jumlah;
    }

    public int pulihkan() throws IOException {
        File asal = folderBackup();
        if (asal == null) {
            throw new IOException("Penyimpanan eksternal tidak tersedia");
        }
        int jumlah = 0;
        for (File f : daftarTxt(asal)) {
            salin(f, new File(folderInternal(), f.getName()));
            jumlah++;
        }
        return jumlah;
    }

    // ===== Fungsi bantu =====

    private File[] daftarTxt(File dir) {
        File[] files = dir.listFiles((d, nama) -> nama.endsWith(".txt"));
        return files == null ? new File[0] : files;
    }

    private Catatan dariFile(File f) {
        try {
            String nama = f.getName();
            Catatan c = new Catatan();
            c.id = Long.parseLong(nama.substring(0, nama.length() - 4));
            String teks = bacaTeks(f);
            int baris = teks.indexOf('\n');
            if (baris >= 0) {
                c.judul = teks.substring(0, baris);
                c.isi = teks.substring(baris + 1);
            } else {
                c.judul = teks;
                c.isi = "";
            }
            c.waktu = f.lastModified();
            return c;
        } catch (Exception e) {
            return null;
        }
    }

    private String bacaTeks(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private void salin(File asal, File tujuan) throws IOException {
        try (InputStream in = new FileInputStream(asal);
             OutputStream out = new FileOutputStream(tujuan)) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
        }
        tujuan.setLastModified(asal.lastModified());
    }
}