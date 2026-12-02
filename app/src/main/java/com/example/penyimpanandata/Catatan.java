package com.example.penyimpanandata;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Catatan {
    public long id;
    public String judul;
    public String isi;
    public long waktu;

    public static String formatWaktu(long waktu) {
        SimpleDateFormat f = new SimpleDateFormat("d MMM yyyy, HH:mm", new Locale("id", "ID"));
        return f.format(new Date(waktu));
    }
}