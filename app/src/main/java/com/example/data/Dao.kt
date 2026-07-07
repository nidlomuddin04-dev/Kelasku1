package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SiswaDao {
    @Query("SELECT * FROM siswa ORDER BY name ASC")
    fun getAllSiswa(): Flow<List<Siswa>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSiswa(siswa: Siswa): Long

    @Query("DELETE FROM siswa WHERE id = :id")
    suspend fun deleteSiswaById(id: Long)

    @Query("SELECT * FROM siswa WHERE id = :id")
    suspend fun getSiswaById(id: Long): Siswa?
}

@Dao
interface AbsensiDao {
    @Query("SELECT * FROM absensi")
    fun getAllAbsensi(): Flow<List<Absensi>>

    @Query("SELECT * FROM absensi WHERE date = :date")
    fun getAbsensiByDate(date: String): Flow<List<Absensi>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAbsensi(absensi: Absensi)

    @Query("DELETE FROM absensi WHERE siswaId = :siswaId")
    suspend fun deleteAbsensiBySiswaId(siswaId: Long)
}

@Dao
interface NilaiDao {
    @Query("SELECT * FROM nilai")
    fun getAllNilai(): Flow<List<Nilai>>

    @Query("SELECT * FROM nilai WHERE siswaId = :siswaId")
    fun getNilaiForSiswa(siswaId: Long): Flow<List<Nilai>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNilai(nilai: Nilai)

    @Query("DELETE FROM nilai WHERE siswaId = :siswaId")
    suspend fun deleteNilaiBySiswaId(siswaId: Long)
}

@Dao
interface AppSettingDao {
    @Query("SELECT * FROM app_settings WHERE `key` = :key")
    suspend fun getSetting(key: String): AppSetting?

    @Query("SELECT * FROM app_settings")
    fun getAllSettingsFlow(): Flow<List<AppSetting>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSetting)
}

@Dao
interface KedisiplinanDao {
    @Query("SELECT * FROM kedisiplinan ORDER BY date DESC, id DESC")
    fun getAllKedisiplinan(): Flow<List<Kedisiplinan>>

    @Query("SELECT * FROM kedisiplinan WHERE siswaId = :siswaId ORDER BY date DESC, id DESC")
    fun getKedisiplinanForSiswa(siswaId: Long): Flow<List<Kedisiplinan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKedisiplinan(kedisiplinan: Kedisiplinan): Long

    @Query("DELETE FROM kedisiplinan WHERE id = :id")
    suspend fun deleteKedisiplinanById(id: Long)

    @Query("DELETE FROM kedisiplinan WHERE siswaId = :siswaId")
    suspend fun deleteKedisiplinanBySiswaId(siswaId: Long)
}

