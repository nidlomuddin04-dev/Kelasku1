package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ClassViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ClassRepository

    val allSiswa: StateFlow<List<Siswa>>
    val allAbsensi: StateFlow<List<Absensi>>
    val allNilai: StateFlow<List<Nilai>>
    val allKedisiplinan: StateFlow<List<Kedisiplinan>>
    val settingsMap: StateFlow<Map<String, String>>

    // Selected Date for Attendance tab
    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Selected Student Filter for Report tab ("all" or a student's ID string)
    private val _selectedReportStudentId = MutableStateFlow("all")
    val selectedReportStudentId: StateFlow<String> = _selectedReportStudentId.asStateFlow()

    // Active Subject List
    val subjectList: List<String>
        get() {
            val settings = settingsMap.value
            return listOf(
                "Matematika",
                "Bahasa Indonesia",
                "Pendidikan Agama Islam (PAI-BP)",
                "Pendidikan Pancasila",
                "Ilmu Pendidikan Alam dan Sosial (IPAS)",
                "Bahasa Jawa",
                "PJOK",
                "Bahasa Inggris",
                "Seni Budaya",
                settings["mulok1_name"]?.ifBlank { "Muatan Lokal 1" } ?: "Muatan Lokal 1",
                settings["mulok2_name"]?.ifBlank { "Muatan Lokal 2" } ?: "Muatan Lokal 2",
                settings["mulok3_name"]?.ifBlank { "Muatan Lokal 3" } ?: "Muatan Lokal 3",
                settings["mulok4_name"]?.ifBlank { "Muatan Lokal 4" } ?: "Muatan Lokal 4",
                settings["mulok5_name"]?.ifBlank { "Muatan Lokal 5" } ?: "Muatan Lokal 5"
            )
        }

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ClassRepository(
            database.siswaDao(),
            database.absensiDao(),
            database.nilaiDao(),
            database.appSettingDao(),
            database.kedisiplinanDao()
        )

        allSiswa = repository.allSiswa
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allAbsensi = repository.allAbsensi
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allNilai = repository.allNilai
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allKedisiplinan = repository.allKedisiplinan
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        settingsMap = repository.allSettingsFlow
            .map { list ->
                val map = list.associate { it.key to it.value }.toMutableMap()
                val defaults = mapOf(
                    "header1" to "PEMERINTAH KABUPATEN GRESIK",
                    "header2" to "DINAS PENDIDIKAN",
                    "header3" to "UPT SD NEGERI 318 GRESIK",
                    "header4" to "Jalan Dahlia Gg III, Serah Panceng Gresik | Email: sdnserah@gmail.com",
                    "principal_name" to "H. Ahmad Dahlan, M.Pd.",
                    "principal_nip" to "19750812 200003 1 002",
                    "show_principal" to "true",
                    "teacher_name" to "Budi Santoso, S.Pd.",
                    "teacher_nip" to "19831124 200801 1 015",
                    "show_teacher" to "true",
                    "report_city" to "Gresik",
                    "report_date" to "6 Juli 2026",
                    "kelas_name" to "VIII-A",
                    "mulok1_name" to "Muatan Lokal 1",
                    "mulok2_name" to "Muatan Lokal 2",
                    "mulok3_name" to "Muatan Lokal 3",
                    "mulok4_name" to "Muatan Lokal 4",
                    "mulok5_name" to "Muatan Lokal 5"
                )
                defaults.forEach { (key, defaultValue) ->
                    if (!map.containsKey(key)) {
                        map[key] = defaultValue
                    }
                }
                map
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

        // Default to today's date
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        _selectedDate.value = sdf.format(Calendar.getInstance().time)

        // Pre-populate with sample data on first launch
        viewModelScope.launch {
            repository.allSiswa.firstOrNull()?.let { list ->
                // Wait for a brief moment or first emission
            }
            // Check list by collect or standard first emission
            val currentSiswaList = repository.allSiswa.first()
            if (currentSiswaList.isEmpty()) {
                prePopulateSampleData()
            }
        }
    }

    private suspend fun prePopulateSampleData() {
        val s1 = repository.insertSiswa(Siswa(name = "Ahmad Fauzi", nis = "202601", nisn = "0123456781", gender = "L", religion = "Islam", phone = "081234567890", parentName = "Slamet Fauzi"))
        val s2 = repository.insertSiswa(Siswa(name = "Siti Aminah", nis = "202602", nisn = "0123456782", gender = "P", religion = "Islam", phone = "081234567891", parentName = "Maimunah"))
        val s3 = repository.insertSiswa(Siswa(name = "Budi Wijaya", nis = "202603", nisn = "0123456783", gender = "L", religion = "Kristen", phone = "081234567892", parentName = "Heri Wijaya"))
        val s4 = repository.insertSiswa(Siswa(name = "Dewa Saputra", nis = "202604", nisn = "0123456784", gender = "L", religion = "Hindu", phone = "081234567893", parentName = "Wayan Saputra"))
        val s5 = repository.insertSiswa(Siswa(name = "Larasati Putri", nis = "202605", nisn = "0123456785", gender = "P", religion = "Islam", phone = "081234567894", parentName = "Joko Suprapto"))

        val studentIds = listOf(s1, s2, s3, s4, s5)

        // Default Grades
        val randomGrades = listOf(
            listOf(85, 90, 80, 88),
            listOf(78, 85, 92, 80),
            listOf(92, 95, 88, 92),
            listOf(70, 75, 72, 78),
            listOf(88, 82, 85, 90)
        )

        studentIds.forEachIndexed { sIdx, sId ->
            subjectList.forEachIndexed { subIdx, sub ->
                val grades = randomGrades[sIdx]
                repository.insertNilai(
                    Nilai(
                        siswaId = sId,
                        subject = sub,
                        tugas = grades[0] + (subIdx * 2) % 10,
                        uh = grades[1] - (subIdx * 1) % 10,
                        pts = grades[2] + (subIdx * 1) % 8,
                        pas = grades[3] - (subIdx * 2) % 8,
                        nh1 = grades[0] - 2,
                        nh2 = grades[1] + 1,
                        nh3 = grades[2] - 1
                    )
                )
            }
        }

        // Default Attendance for past 3 days
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        val statuses = listOf("Hadir", "Hadir", "Izin", "Sakit", "Alfa")

        for (i in 0..2) {
            val dateStr = sdf.format(cal.time)
            studentIds.forEachIndexed { index, sId ->
                // Ahmadi Fauzi always Hadir, others vary
                val status = if (index == 0) "Hadir" else statuses[(index + i) % statuses.size]
                repository.insertAbsensi(Absensi(date = dateStr, siswaId = sId, status = status))
            }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
    }

    // Student operations
    fun addSiswa(siswa: Siswa) {
        viewModelScope.launch {
            repository.insertSiswa(siswa)
        }
    }

    fun deleteSiswa(id: Long) {
        viewModelScope.launch {
            repository.deleteSiswa(id)
        }
    }

    // Attendance operations
    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun setAbsensiStatus(siswaId: Long, status: String) {
        viewModelScope.launch {
            repository.insertAbsensi(
                Absensi(
                    date = _selectedDate.value,
                    siswaId = siswaId,
                    status = status
                )
            )
        }
    }

    // Grade operations
    fun updateNilai(nilai: Nilai) {
        viewModelScope.launch {
            repository.insertNilai(nilai)
        }
    }

    // Settings operations
    fun updateSetting(key: String, value: String) {
        viewModelScope.launch {
            repository.insertSetting(key, value)
        }
    }

    // Report filter operations
    fun selectReportStudent(studentId: String) {
        _selectedReportStudentId.value = studentId
    }

    // Export Helper: Generates a CSV formatted string of students, attendance, or grades
    fun getExportDataCsv(type: String): String {
        val sList = allSiswa.value
        val aList = allAbsensi.value
        val nList = allNilai.value
        val settings = settingsMap.value

        val builder = StringBuilder()

        when (type) {
            "siswa" -> {
                builder.append("ID,Nama Siswa,NIS,NISN,Gender,Agama,No HP,Orang Tua\n")
                sList.forEach { s ->
                    builder.append("${s.id},\"${s.name}\",\"${s.nis}\",\"${s.nisn}\",\"${s.gender}\",\"${s.religion}\",\"${s.phone}\",\"${s.parentName}\"\n")
                }
            }
            "absensi" -> {
                builder.append("Nama Siswa,NIS,Hadir,Izin,Sakit,Alfa\n")
                sList.forEach { s ->
                    var h = 0; var i = 0; var sa = 0; var a = 0
                    aList.filter { it.siswaId == s.id }.forEach { rec ->
                        when (rec.status) {
                            "Hadir" -> h++
                            "Izin" -> i++
                            "Sakit" -> sa++
                            "Alfa" -> a++
                        }
                    }
                    builder.append("\"${s.name}\",\"${s.nis}\",$h,$i,$sa,$a\n")
                }
            }
            "nilai" -> {
                val studentFilter = selectedReportStudentId.value
                if (studentFilter == "all") {
                    builder.append("Nama Siswa,NIS," + subjectList.joinToString(",") + ",Rata-rata\n")
                    sList.forEach { s ->
                        val grades = subjectList.map { sub -> getStudentSubjectGrade(s.id, sub) }
                        val validGrades = grades.filter { it > 0 }
                        val avg = if (validGrades.isNotEmpty()) Math.round(validGrades.average().toFloat()) else 0
                        builder.append("\"${s.name}\",\"${s.nis}\"," + grades.joinToString(",") + ",$avg\n")
                    }
                } else {
                    val s = sList.find { it.id.toString() == studentFilter }
                    if (s != null) {
                        builder.append("Laporan Hasil Belajar Siswa: ${s.name} (NIS: ${s.nis})\n\n")
                        builder.append("Mata Pelajaran,Rekap NH,Nilai Praktis,PTT/STS,SAS/SAT,Nilai Akhir,Predikat\n")
                        subjectList.forEach { sub ->
                            val record = nList.find { it.siswaId == s.id && it.subject == sub }
                            val harianScores = listOf(record?.nh1 ?: 0, record?.nh2 ?: 0, record?.nh3 ?: 0, record?.uh ?: 0).filter { it > 0 }
                            val rekapNH = if (harianScores.isNotEmpty()) Math.round(harianScores.average().toFloat()) else 0
                            val na = getStudentSubjectGrade(s.id, sub)
                            builder.append("\"$sub\",$rekapNH,${record?.tugas ?: 0},${record?.pts ?: 0},${record?.pas ?: 0},$na,\"${getPredicate(na)}\"\n")
                        }
                    }
                }
            }
        }
        return builder.toString()
    }

    // Helper functions for grades calculations in Kotlin (mirroring React)
    fun getStudentSubjectGrade(studentId: Long, subject: String): Int {
        val record = allNilai.value.find { it.siswaId == studentId && it.subject == subject } ?: return 0
        
        val harianScores = listOf(record.nh1, record.nh2, record.nh3, record.uh).filter { it > 0 }
        val rekapNH = if (harianScores.isNotEmpty()) Math.round(harianScores.average().toFloat()) else 0
        
        val activeComponents = mutableListOf<Int>()
        if (rekapNH > 0) activeComponents.add(rekapNH)
        if (record.tugas > 0) activeComponents.add(record.tugas) // Nilai Praktis
        if (record.pts > 0) activeComponents.add(record.pts)     // PTT/STS
        if (record.pas > 0) activeComponents.add(record.pas)     // SAS/SAT
        
        if (activeComponents.isEmpty()) return 0
        return Math.round(activeComponents.average().toFloat())
    }

    fun getPredicate(score: Int): String {
        return when {
            score >= 90 -> "A (Sangat Baik)"
            score >= 80 -> "B (Baik)"
            score >= 70 -> "C (Cukup)"
            score >= 60 -> "D (Kurang)"
            else -> "E (Sangat Kurang)"
        }
    }

    fun insertKedisiplinan(siswaId: Long, category: String, type: String, note: String, point: Int = 0) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
            repository.insertKedisiplinan(
                Kedisiplinan(
                    siswaId = siswaId,
                    date = dateStr,
                    category = category,
                    type = type,
                    note = note,
                    point = point
                )
            )
        }
    }

    fun deleteKedisiplinan(id: Long) {
        viewModelScope.launch {
            repository.deleteKedisiplinan(id)
        }
    }
}
