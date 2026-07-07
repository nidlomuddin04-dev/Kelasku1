package com.example.data

import kotlinx.coroutines.flow.Flow

class ClassRepository(
    private val siswaDao: SiswaDao,
    private val absensiDao: AbsensiDao,
    private val nilaiDao: NilaiDao,
    private val appSettingDao: AppSettingDao,
    private val kedisiplinanDao: KedisiplinanDao
) {
    val allSiswa: Flow<List<Siswa>> = siswaDao.getAllSiswa()
    val allAbsensi: Flow<List<Absensi>> = absensiDao.getAllAbsensi()
    val allNilai: Flow<List<Nilai>> = nilaiDao.getAllNilai()
    val allSettingsFlow: Flow<List<AppSetting>> = appSettingDao.getAllSettingsFlow()
    val allKedisiplinan: Flow<List<Kedisiplinan>> = kedisiplinanDao.getAllKedisiplinan()

    fun getKedisiplinanForSiswa(siswaId: Long): Flow<List<Kedisiplinan>> {
        return kedisiplinanDao.getKedisiplinanForSiswa(siswaId)
    }

    suspend fun insertSiswa(siswa: Siswa): Long {
        return siswaDao.insertSiswa(siswa)
    }

    suspend fun deleteSiswa(id: Long) {
        siswaDao.deleteSiswaById(id)
        absensiDao.deleteAbsensiBySiswaId(id)
        nilaiDao.deleteNilaiBySiswaId(id)
        kedisiplinanDao.deleteKedisiplinanBySiswaId(id)
    }

    suspend fun insertAbsensi(absensi: Absensi) {
        absensiDao.insertAbsensi(absensi)
    }

    suspend fun insertNilai(nilai: Nilai) {
        nilaiDao.insertNilai(nilai)
    }

    suspend fun insertSetting(key: String, value: String) {
        appSettingDao.insertSetting(AppSetting(key, value))
    }

    suspend fun getSettingValue(key: String): String? {
        return appSettingDao.getSetting(key)?.value
    }

    suspend fun insertKedisiplinan(kedisiplinan: Kedisiplinan): Long {
        return kedisiplinanDao.insertKedisiplinan(kedisiplinan)
    }

    suspend fun deleteKedisiplinan(id: Long) {
        kedisiplinanDao.deleteKedisiplinanById(id)
    }
}
