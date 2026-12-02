package com.example.penyimpanandata;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class Pengaturan {

    private static final String PREF_FILE = "com.example.penyimpanandata.prefs";
    private static final String KEY_NAMA = "nama";
    private static final String KEY_GELAP = "mode_gelap";
    private static final String KEY_DRAFT_JUDUL = "draft_judul";
    private static final String KEY_DRAFT_ISI = "draft_isi";

    private final SharedPreferences pref;

    public Pengaturan(Context context) {
        pref = context.getApplicationContext()
                .getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public String getNama() {
        return pref.getString(KEY_NAMA, "");
    }

    public void setNama(String nama) {
        pref.edit().putString(KEY_NAMA, nama).apply();
    }

    public boolean isGelap() {
        return pref.getBoolean(KEY_GELAP, false);
    }

    public void setGelap(boolean gelap) {
        pref.edit().putBoolean(KEY_GELAP, gelap).apply();
    }

    public void terapkanTema() {
        AppCompatDelegate.setDefaultNightMode(isGelap()
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public String getDraftJudul() {
        return pref.getString(KEY_DRAFT_JUDUL, "");
    }

    public String getDraftIsi() {
        return pref.getString(KEY_DRAFT_ISI, "");
    }

    public void simpanDraft(String judul, String isi) {
        pref.edit().putString(KEY_DRAFT_JUDUL, judul).putString(KEY_DRAFT_ISI, isi).apply();
    }

    public void hapusDraft() {
        pref.edit().remove(KEY_DRAFT_JUDUL).remove(KEY_DRAFT_ISI).apply();
    }
}