package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "siswa")
data class Siswa(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nis: String,
    val nisn: String,
    val gender: String, // "L" or "P"
    val religion: String,
    val phone: String,
    val parentName: String
)

@Entity(tableName = "absensi", primaryKeys = ["date", "siswaId"])
data class Absensi(
    val date: String, // YYYY-MM-DD
    val siswaId: Long,
    val status: String // "Hadir", "Izin", "Sakit", "Alfa"
)

@Entity(tableName = "nilai", primaryKeys = ["siswaId", "subject"])
data class Nilai(
    val siswaId: Long,
    val subject: String, // e.g. "Matematika", "Sains (IPA)", etc.
    val tugas: Int = 0,
    val uh: Int = 0,
    val pts: Int = 0,
    val pas: Int = 0,
    val nh1: Int = 0,
    val nh2: Int = 0,
    val nh3: Int = 0
)

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "kedisiplinan")
data class Kedisiplinan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siswaId: Long,
    val date: String, // YYYY-MM-DD
    val category: String, // "Kerapihan", "Ketertiban", "Kerajinan", "Sikap/Perilaku", "Lainnya"
    val type: String, // "Positif" or "Negatif"
    val note: String,
    val point: Int = 0
)

