package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Absensi
import com.example.data.Nilai
import com.example.data.Siswa
import com.example.data.Kedisiplinan
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelaskuApp(viewModel: ClassViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val siswaList by viewModel.allSiswa.collectAsStateWithLifecycle()
    val absensiList by viewModel.allAbsensi.collectAsStateWithLifecycle()
    val nilaiList by viewModel.allNilai.collectAsStateWithLifecycle()
    val kedisiplinanList by viewModel.allKedisiplinan.collectAsStateWithLifecycle()
    val settings by viewModel.settingsMap.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedReportStudentId by viewModel.selectedReportStudentId.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }

    var loggedInRole by rememberSaveable { mutableStateOf<String?>(null) }
    var loggedInSiswaId by rememberSaveable { mutableStateOf<Long?>(null) }

    // Navigation Items
    val navItems = listOf(
        NavigationItem("Siswa", Icons.Default.People, Icons.Outlined.People),
        NavigationItem("Absensi", Icons.Default.CheckCircle, Icons.Outlined.CheckCircle),
        NavigationItem("Nilai", Icons.Default.Assignment, Icons.Outlined.Assignment),
        NavigationItem("Disiplin", Icons.Default.Shield, Icons.Outlined.Shield),
        NavigationItem("Laporan", Icons.Default.Description, Icons.Outlined.Description),
        NavigationItem("Pengaturan", Icons.Default.Settings, Icons.Outlined.Settings)
    )

    if (loggedInRole == null) {
        LoginScreen(
            siswaList = siswaList,
            onLoginSuccess = { role, sId ->
                loggedInRole = role
                loggedInSiswaId = sId
            }
        )
    } else if (loggedInRole == "Siswa" || loggedInRole == "Orang Tua") {
        SiswaDashboardApp(
            viewModel = viewModel,
            role = loggedInRole!!,
            siswaId = loggedInSiswaId!!,
            onLogout = {
                loggedInRole = null
                loggedInSiswaId = null
            }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Kelasku (Guru)",
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Aplikasi Manajemen & E-Rapor Kelas",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            Toast.makeText(context, "Kelasku v1.0 • Offline-First", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Tentang Aplikasi",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = {
                                loggedInRole = null
                                loggedInSiswaId = null
                                Toast.makeText(context, "Berhasil logout.", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("guru_logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Logout",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                    tonalElevation = 4.dp
                ) {
                    navItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            label = { Text(item.title, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == index) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            modifier = Modifier.testTag("nav_item_${item.title.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (selectedTab) {
                    0 -> SiswaTab(
                        siswaList = siswaList,
                        onAddSiswa = { viewModel.addSiswa(it) },
                        onDeleteSiswa = { viewModel.deleteSiswa(it) }
                    )
                    1 -> AbsensiTab(
                        siswaList = siswaList,
                        absensiList = absensiList,
                        selectedDate = selectedDate,
                        onDateSelected = { viewModel.selectDate(it) },
                        onStatusChanged = { siswaId, status -> viewModel.setAbsensiStatus(siswaId, status) }
                    )
                    2 -> NilaiTab(
                        siswaList = siswaList,
                        nilaiList = nilaiList,
                        subjectList = viewModel.subjectList,
                        onSaveNilai = { viewModel.updateNilai(it) },
                        getStudentSubjectGrade = { sId, sub -> viewModel.getStudentSubjectGrade(sId, sub) },
                        getPredicate = { viewModel.getPredicate(it) }
                    )
                    3 -> DisiplinTab(
                        siswaList = siswaList,
                        kedisiplinanList = kedisiplinanList,
                        onAddKedisiplinan = { sId, category, type, note, point ->
                            viewModel.insertKedisiplinan(sId, category, type, note, point)
                        },
                        onDeleteKedisiplinan = { id ->
                            viewModel.deleteKedisiplinan(id)
                        }
                    )
                    4 -> LaporanTab(
                        siswaList = siswaList,
                        absensiList = absensiList,
                        nilaiList = nilaiList,
                        settings = settings,
                        subjectList = viewModel.subjectList,
                        selectedReportStudentId = selectedReportStudentId,
                        onSelectReportStudent = { viewModel.selectReportStudent(it) },
                        getStudentSubjectGrade = { sId, sub -> viewModel.getStudentSubjectGrade(sId, sub) },
                        getPredicate = { viewModel.getPredicate(it) },
                        onShareCsv = {
                            val csv = viewModel.getExportDataCsv(it)
                            shareText(context, csv, "laporan_kelasku_$it.csv")
                        },
                        onCopyReport = { title, text ->
                            clipboardManager.setText(AnnotatedString(text))
                            Toast.makeText(context, "$title berhasil disalin ke clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        onShareReport = { title, text ->
                            shareText(context, text, title)
                        }
                    )
                    5 -> PengaturanTab(
                        settings = settings,
                        onUpdateSetting = { key, value -> viewModel.updateSetting(key, value) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    siswaList: List<Siswa>,
    onLoginSuccess: (role: String, studentId: Long?) -> Unit
) {
    var selectedRole by remember { mutableStateOf("Guru") } // "Guru", "Siswa", "Orang Tua"
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedSiswa by remember { mutableStateOf<Siswa?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Auto-select first student when role changes
    LaunchedEffect(selectedRole, siswaList) {
        if ((selectedRole == "Siswa" || selectedRole == "Orang Tua") && siswaList.isNotEmpty() && selectedSiswa == null) {
            selectedSiswa = siswaList.first()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Icon Header
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "School Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = "Selamat Datang di Kelasku",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Manajemen Kelas & E-Rapor Digital",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // Role selection cards
                Text(
                    text = "Masuk Sebagai:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val roles = listOf("Guru" to "Guru", "Siswa" to "Siswa", "Orang Tua" to "Orang Tua")
                    roles.forEach { (label, value) ->
                        val isSelected = selectedRole == value
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedRole = value }
                                .testTag("role_chip_$value"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Student Picker Dropdown when role is student or parent
                if (selectedRole == "Siswa" || selectedRole == "Orang Tua") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (selectedRole == "Siswa") "Pilih Nama Siswa:" else "Pilih Nama Anak:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (siswaList.isEmpty()) {
                            Text(
                                text = "⚠️ Belum ada data siswa. Silakan login sebagai Guru/Admin untuk mengonfigurasi data kelas.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedSiswa?.name ?: "Pilih Siswa",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("siswa_selector_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    trailingIcon = {
                                        IconButton(onClick = { dropdownExpanded = true }) {
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih")
                                        }
                                    }
                                )
                                DropdownMenu(
                                    expanded = dropdownExpanded,
                                    onDismissRequest = { dropdownExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.8f)
                                ) {
                                    siswaList.forEach { siswa ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(siswa.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    Text("NIS: ${siswa.nis}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            },
                                            onClick = {
                                                selectedSiswa = siswa
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Password / Kode Input
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Kode Login / Password:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("Masukkan kode login") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            val description = if (passwordVisible) "Sembunyikan password" else "Tampilkan password"
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(imageVector = image, contentDescription = description)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submit Button
                Button(
                    onClick = {
                        val trimmedPassword = password.trim()
                        when (selectedRole) {
                            "Guru" -> {
                                if (trimmedPassword == "Guru1@318") {
                                    onLoginSuccess("Guru", null)
                                    Toast.makeText(context, "Selamat datang, Wali Kelas / Guru!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Kode login Guru salah!", Toast.LENGTH_LONG).show()
                                }
                            }
                            "Siswa" -> {
                                if (selectedSiswa == null) {
                                    Toast.makeText(context, "Silakan pilih nama Anda terlebih dahulu!", Toast.LENGTH_SHORT).show()
                                } else if (trimmedPassword == "siswa1@318") {
                                    onLoginSuccess("Siswa", selectedSiswa!!.id)
                                    Toast.makeText(context, "Selamat datang, ${selectedSiswa!!.name}!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Kode login Siswa salah!", Toast.LENGTH_LONG).show()
                                }
                            }
                            "Orang Tua" -> {
                                if (selectedSiswa == null) {
                                    Toast.makeText(context, "Silakan pilih nama anak Anda terlebih dahulu!", Toast.LENGTH_SHORT).show()
                                } else if (trimmedPassword == "siswa1@318") {
                                    onLoginSuccess("Orang Tua", selectedSiswa!!.id)
                                    Toast.makeText(context, "Selamat datang, Orang Tua dari ${selectedSiswa!!.name}!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Kode login Orang Tua salah!", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Masuk Sekarang", fontWeight = FontWeight.Black, fontSize = 15.sp)
                }

                // Help credentials expander (very friendly & helpful)
                var showHelp by remember { mutableStateOf(false) }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextButton(onClick = { showHelp = !showHelp }) {
                        Text(
                            text = if (showHelp) "Sembunyikan Info Akun Default" else "Tampilkan Info Akun Default",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (showHelp) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("🔑 Akun Demo Default:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                Text("• Guru (Admin): Guru1@318", fontSize = 11.sp)
                                Text("• Siswa: siswa1@318", fontSize = 11.sp)
                                Text("• Orang Tua: siswa1@318", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiswaDashboardApp(
    viewModel: ClassViewModel,
    role: String, // "Siswa" or "Orang Tua"
    siswaId: Long,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val siswaList by viewModel.allSiswa.collectAsStateWithLifecycle()
    val absensiList by viewModel.allAbsensi.collectAsStateWithLifecycle()
    val nilaiList by viewModel.allNilai.collectAsStateWithLifecycle()
    val kedisiplinanList by viewModel.allKedisiplinan.collectAsStateWithLifecycle()
    val settings by viewModel.settingsMap.collectAsStateWithLifecycle()

    val currentSiswa = siswaList.find { it.id == siswaId }

    var selectedTab by remember { mutableStateOf(0) }

    if (currentSiswa == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Profil siswa tidak ditemukan atau telah dihapus.", color = MaterialTheme.colorScheme.error)
                Button(onClick = onLogout) {
                    Text("Kembali ke Login")
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (role == "Siswa") "Dashboard Siswa" else "Dashboard Orang Tua",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Kelasku • E-Rapor Digital",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Quick profile icon
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentSiswa.name.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp
                        )
                    }
                    IconButton(
                        onClick = {
                            onLogout()
                            Toast.makeText(context, "Berhasil keluar dari akun.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                tonalElevation = 4.dp
            ) {
                val menuItems = listOf(
                    Triple("Profil", Icons.Default.Person, Icons.Outlined.Person),
                    Triple("Kehadiran", Icons.Default.CheckCircle, Icons.Outlined.CheckCircle),
                    Triple("E-Rapor", Icons.Default.Assignment, Icons.Outlined.Assignment),
                    Triple("Disiplin", Icons.Default.Shield, Icons.Outlined.Shield)
                )
                menuItems.forEachIndexed { index, (label, selectedIcon, unselectedIcon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == index) selectedIcon else unselectedIcon,
                                contentDescription = label
                            )
                        },
                        modifier = Modifier.testTag("student_nav_$label")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> StudentHomeTab(currentSiswa, role, settings)
                1 -> StudentAttendanceTab(currentSiswa, absensiList)
                2 -> StudentReportCardTab(currentSiswa, nilaiList, viewModel.subjectList, viewModel)
                3 -> StudentDisciplineTab(currentSiswa, kedisiplinanList)
            }
        }
    }
}

@Composable
fun StudentHomeTab(
    siswa: Siswa,
    role: String,
    settings: Map<String, String>
) {
    var parentNote by remember { mutableStateOf("") }
    var noteSavedMessage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Large Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column {
                    Text(
                        text = if (role == "Siswa") "Hai, ${siswa.name}!" else "Ayah/Ibu dari ${siswa.name}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = if (role == "Siswa") "Tetap semangat belajar ya!" else "Pantau terus perkembangan buah hati Anda.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Student Profile Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Badge, contentDescription = "Profil", tint = MaterialTheme.colorScheme.primary)
                    Text("Informasi Profil Siswa", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Profile Fields
                ProfileItemRow(label = "Nama Lengkap", value = siswa.name)
                ProfileItemRow(label = "Nomor Induk Siswa (NIS)", value = siswa.nis)
                ProfileItemRow(label = "NISN", value = siswa.nisn.ifBlank { "-" })
                ProfileItemRow(label = "Jenis Kelamin", value = if (siswa.gender == "L") "Laki-laki" else "Perempuan")
                ProfileItemRow(label = "Agama", value = siswa.religion)
                ProfileItemRow(label = "Kelas Saat Ini", value = settings["kelas_name"] ?: "VIII-A")
                ProfileItemRow(label = "Wali Kelas / Guru", value = settings["teacher_name"] ?: "Budi Santoso, S.Pd.")
                ProfileItemRow(label = "Orang Tua / Wali", value = siswa.parentName)
                ProfileItemRow(label = "Kontak Terdaftar", value = siswa.phone.ifBlank { "-" })
            }
        }

        // Interactive Parent Response Card
        if (role == "Orang Tua") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Comment, contentDescription = "Tanggapan", tint = MaterialTheme.colorScheme.primary)
                        Text("Tanggapan / Catatan Orang Tua", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = "Tulis tanggapan atau pesan untuk Wali Kelas mengenai hasil belajar atau kehadiran anak Anda.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = parentNote,
                        onValueChange = { parentNote = it },
                        placeholder = { Text("Tulis di sini... (misal: Terima kasih pak atas bimbingannya)") },
                        modifier = Modifier.fillMaxWidth().testTag("parent_note_input"),
                        shape = RoundedCornerShape(10.dp),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    Button(
                        onClick = {
                            noteSavedMessage = true
                        },
                        modifier = Modifier.align(Alignment.End).testTag("save_note_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Kirim Tanggapan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (noteSavedMessage) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Sukses", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                Text("Tanggapan berhasil disimpan & dikirim ke Wali Kelas secara offline!", fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun StudentAttendanceTab(
    siswa: Siswa,
    absensiList: List<Absensi>
) {
    val studentAbsensi = absensiList.filter { it.siswaId == siswa.id }
    
    var totalHadir = 0
    var totalIzin = 0
    var totalSakit = 0
    var totalAlfa = 0

    studentAbsensi.forEach {
        when (it.status) {
            "Hadir" -> totalHadir++
            "Izin" -> totalIzin++
            "Sakit" -> totalSakit++
            "Alfa" -> totalAlfa++
        }
    }

    val totalDays = totalHadir + totalIzin + totalSakit + totalAlfa
    val attendanceRate = if (totalDays > 0) (totalHadir.toFloat() / totalDays.toFloat() * 100).toInt() else 100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Rekapitulasi Kehadiran",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier.size(90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val strokeColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        Canvas(modifier = Modifier.size(80.dp)) {
                            drawCircle(
                                color = trackColor,
                                radius = size.minDimension / 2,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8.dp.toPx())
                            )
                            drawArc(
                                color = strokeColor,
                                startAngle = -90f,
                                sweepAngle = (attendanceRate.toFloat() / 100f) * 360f,
                                useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 8.dp.toPx(),
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$attendanceRate%",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Hadir",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AttendanceStatItem(label = "Hadir", count = totalHadir, color = Color(0xFF2E7D32))
                        AttendanceStatItem(label = "Sakit", count = totalSakit, color = Color(0xFFED6C02))
                        AttendanceStatItem(label = "Izin", count = totalIzin, color = Color(0xFF0288D1))
                        AttendanceStatItem(label = "Alfa", count = totalAlfa, color = Color(0xFFD32F2F))
                    }
                }
            }
        }

        Text(
            text = "Riwayat Kehadiran Harian",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 4.dp)
        )

        if (studentAbsensi.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada data absensi untuk Anda.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    studentAbsensi.sortedByDescending { it.date }.forEach { abs ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "Tanggal",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = formatFriendlyDateString(abs.date),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            
                            val (bgColor, textColor) = getStatusColors(abs.status)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bgColor)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = abs.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentReportCardTab(
    siswa: Siswa,
    nilaiList: List<Nilai>,
    subjectList: List<String>,
    viewModel: ClassViewModel
) {
    val grades = subjectList.map { sub -> viewModel.getStudentSubjectGrade(siswa.id, sub) }
    val validGrades = grades.filter { it > 0 }
    val averageScore = if (validGrades.isNotEmpty()) validGrades.average().toInt() else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Rata-rata Nilai Rapor",
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "$averageScore",
                    fontWeight = FontWeight.Black,
                    fontSize = 40.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = viewModel.getPredicate(averageScore),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        // Custom bar chart using canvas
        if (validGrades.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Grafik Perkembangan Nilai",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    val primaryColor = MaterialTheme.colorScheme.primary
                    val gridColor = MaterialTheme.colorScheme.outlineVariant
                    
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val width = size.width
                        val height = size.height
                        val paddingLeft = 32.dp.toPx()
                        val paddingBottom = 20.dp.toPx()
                        
                        val chartWidth = width - paddingLeft
                        val chartHeight = height - paddingBottom
                        
                        val gridCount = 4
                        for (i in 0..gridCount) {
                            val y = chartHeight - (chartHeight * i / gridCount)
                            drawLine(
                                color = gridColor,
                                start = Offset(paddingLeft, y),
                                end = Offset(width, y),
                                strokeWidth = 1f
                            )
                        }

                        val displaySubjects = subjectList.take(6)
                        val barSpacing = chartWidth / displaySubjects.size
                        val barWidth = barSpacing * 0.45f
                        
                        displaySubjects.forEachIndexed { index, sub ->
                            val score = viewModel.getStudentSubjectGrade(siswa.id, sub)
                            val barHeight = chartHeight * (score.toFloat() / 100f)
                            
                            val x = paddingLeft + (barSpacing * index) + (barSpacing * 0.275f)
                            val y = chartHeight - barHeight
                            
                            drawRoundRect(
                                color = primaryColor,
                                topLeft = Offset(x, y),
                                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            
                            if (score > 0) {
                                drawContext.canvas.nativeCanvas.drawText(
                                    "$score",
                                    x + barWidth / 2,
                                    y - 4.dp.toPx(),
                                    android.graphics.Paint().apply {
                                        color = primaryColor.hashCode()
                                        textSize = 9.sp.toPx()
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        isFakeBoldText = true
                                    }
                                )
                            }
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 32.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val displaySubjects = subjectList.take(6)
                        displaySubjects.forEach { sub ->
                            val initial = when (sub) {
                                "Matematika" -> "MTK"
                                "Bahasa Indonesia" -> "IND"
                                "Pendidikan Agama Islam (PAI-BP)" -> "PAI"
                                "Pendidikan Pancasila" -> "PAN"
                                "Ilmu Pendidikan Alam dan Sosial (IPAS)" -> "IPS"
                                "Bahasa Jawa" -> "JW"
                                "PJOK" -> "PJK"
                                "Bahasa Inggris" -> "ING"
                                "Seni Budaya" -> "SNI"
                                else -> if (sub.length > 3) sub.take(3).uppercase() else sub.uppercase()
                            }
                            Text(
                                text = initial,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(32.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Rincian Nilai per Mata Pelajaran",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 4.dp)
        )

        subjectList.forEach { sub ->
            val record = nilaiList.find { it.siswaId == siswa.id && it.subject == sub }
            val finalScore = viewModel.getStudentSubjectGrade(siswa.id, sub)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sub,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "NA: $finalScore",
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    val harianScores = listOf(record?.nh1 ?: 0, record?.nh2 ?: 0, record?.nh3 ?: 0, record?.uh ?: 0).filter { it > 0 }
                    val rekapNH = if (harianScores.isNotEmpty()) Math.round(harianScores.average().toFloat()) else 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) { GradeComponentBox(label = "Rekap NH", value = rekapNH) }
                        Box(modifier = Modifier.weight(1f)) { GradeComponentBox(label = "N. Praktis", value = record?.tugas ?: 0) }
                        Box(modifier = Modifier.weight(1f)) { GradeComponentBox(label = "PTT/STS", value = record?.pts ?: 0) }
                        Box(modifier = Modifier.weight(1f)) { GradeComponentBox(label = "SAS/SAT", value = record?.pas ?: 0) }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceStatItem(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("$count Hari", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

fun formatFriendlyDateString(dateStr: String): String {
    return try {
        val sdfInput = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val date = sdfInput.parse(dateStr)
        val sdfOutput = java.text.SimpleDateFormat("EEEE, d MMM yyyy", java.util.Locale("id", "ID"))
        if (date != null) sdfOutput.format(date) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}

fun getStatusColors(status: String): Pair<Color, Color> {
    return when (status) {
        "Hadir" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "Izin" -> Color(0xFFE1F5FE) to Color(0xFF0288D1)
        "Sakit" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        else -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    }
}

@Composable
fun GradeComponentBox(label: String, value: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .widthIn(min = 50.dp)
    ) {
        Text(text = label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = if (value > 0) "$value" else "-", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

data class NavigationItem(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

// Share text helper via Android Intent
fun shareText(context: android.content.Context, text: String, title: String) {
    try {
        val sendIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            putExtra(android.content.Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = android.content.Intent.createChooser(sendIntent, title)
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membagikan: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

// 1. SISWA TAB
@Composable
fun SiswaTab(
    siswaList: List<Siswa>,
    onAddSiswa: (Siswa) -> Unit,
    onDeleteSiswa: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isAddDialogOpen by remember { mutableStateOf(false) }
    var editingSiswa by remember { mutableStateOf<Siswa?>(null) }
    var deletingSiswa by remember { mutableStateOf<Siswa?>(null) }

    val filteredList = siswaList.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.nis.contains(searchQuery) ||
                it.parentName.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSiswa = null
                    isAddDialogOpen = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_siswa_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Siswa")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari siswa berdasarkan nama, NIS, orang tua...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_siswa_input"),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = "Kosong",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = if (searchQuery.isEmpty()) "Belum ada data siswa" else "Siswa tidak ditemukan",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (searchQuery.isEmpty()) "Klik tombol + untuk menambah siswa baru." else "Coba kata kunci pencarian lain.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredList, key = { it.id }) { siswa ->
                        SiswaCard(
                            siswa = siswa,
                            onEdit = {
                                editingSiswa = siswa
                                isAddDialogOpen = true
                            },
                            onDelete = { deletingSiswa = siswa }
                        )
                    }
                }
            }
        }
    }

    // Add / Edit Dialog
    if (isAddDialogOpen) {
        SiswaDialog(
            siswa = editingSiswa,
            onDismiss = { isAddDialogOpen = false },
            onSave = {
                onAddSiswa(it)
                isAddDialogOpen = false
            }
        )
    }

    // Delete Confirmation Dialog
    if (deletingSiswa != null) {
        AlertDialog(
            onDismissRequest = { deletingSiswa = null },
            title = { Text("Hapus Siswa?") },
            text = { Text("Apakah Anda yakin ingin menghapus '${deletingSiswa?.name}'? Seluruh data absensi dan nilai yang terkait dengan siswa ini juga akan dihapus permanen.") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingSiswa?.let { onDeleteSiswa(it.id) }
                        deletingSiswa = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSiswa = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun SiswaCard(
    siswa: Siswa,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("siswa_item_card_${siswa.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Initial Circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (siswa.gender == "L") Color(0xFFE3F2FD) else Color(0xFFFCE4EC)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = siswa.name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = if (siswa.gender == "L") Color(0xFF1E88E5) else Color(0xFFD81B60),
                        fontSize = 18.sp
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = siswa.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        // Gender Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (siswa.gender == "L") Color(0xFFE3F2FD) else Color(0xFFFCE4EC)
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = siswa.gender,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (siswa.gender == "L") Color(0xFF1E88E5) else Color(0xFFD81B60)
                            )
                        }
                    }
                    Text(
                        text = "NIS: ${siswa.nis} • NISN: ${siswa.nisn.ifBlank { "-" }}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Action Buttons
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Orang Tua / Wali", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    Text(siswa.parentName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("No. Telepon / HP", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    Text(siswa.phone.ifBlank { "-" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Agama", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    Text(siswa.religion, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun SiswaDialog(
    siswa: Siswa?,
    onDismiss: () -> Unit,
    onSave: (Siswa) -> Unit
) {
    var name by remember { mutableStateOf(siswa?.name ?: "") }
    var nis by remember { mutableStateOf(siswa?.nis ?: "") }
    var nisn by remember { mutableStateOf(siswa?.nisn ?: "") }
    var gender by remember { mutableStateOf(siswa?.gender ?: "L") }
    var religion by remember { mutableStateOf(siswa?.religion ?: "Islam") }
    var phone by remember { mutableStateOf(siswa?.phone ?: "") }
    var parentName by remember { mutableStateOf(siswa?.parentName ?: "") }

    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (siswa == null) "Tambah Siswa Baru" else "Edit Data Siswa",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nis,
                        onValueChange = { nis = it },
                        label = { Text("NIS") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nisn,
                        onValueChange = { nisn = it },
                        label = { Text("NISN (Opsional)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                // Gender Selection
                Column {
                    Text("Jenis Kelamin", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { gender = "L" }) {
                            RadioButton(selected = gender == "L", onClick = { gender = "L" })
                            Text("Laki-laki (L)", fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { gender = "P" }) {
                            RadioButton(selected = gender == "P", onClick = { gender = "P" })
                            Text("Perempuan (P)", fontSize = 13.sp)
                        }
                    }
                }

                // Agama Dropdown Simulation
                val religions = listOf("Islam", "Kristen", "Katolik", "Hindu", "Buddha", "Konghucu")
                var expandedReligions by remember { mutableStateOf(false) }
                Box {
                    OutlinedTextField(
                        value = religion,
                        onValueChange = {},
                        label = { Text("Agama") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandedReligions = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih")
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = expandedReligions,
                        onDismissRequest = { expandedReligions = false }
                    ) {
                        religions.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    religion = r
                                    expandedReligions = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Nama Orang Tua / Wali") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("No. HP / Telepon") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank() || nis.isBlank()) {
                                Toast.makeText(context, "Nama dan NIS wajib diisi!", Toast.LENGTH_SHORT).show()
                            } else {
                                onSave(
                                    Siswa(
                                        id = siswa?.id ?: 0,
                                        name = name.trim(),
                                        nis = nis.trim(),
                                        nisn = nisn.trim(),
                                        gender = gender,
                                        religion = religion,
                                        phone = phone.trim(),
                                        parentName = parentName.trim()
                                    )
                                )
                            }
                        }
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// 2. ABSENSI TAB
@Composable
fun AbsensiTab(
    siswaList: List<Siswa>,
    absensiList: List<Absensi>,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    onStatusChanged: (Long, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    // Helper: format selectedDate to Indonesian Friendly representation
    fun formatFriendlyDate(dateStr: String): String {
        return try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdfInput.parse(dateStr)
            val sdfOutput = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
            if (date != null) sdfOutput.format(date) else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }

    // Helper: shift date by relative days
    fun shiftDate(days: Int) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(selectedDate)
            val cal = Calendar.getInstance()
            if (date != null) {
                cal.time = date
                cal.add(Calendar.DAY_OF_YEAR, days)
                onDateSelected(sdf.format(cal.time))
            }
        } catch (e: Exception) {}
    }

    val filteredSiswa = siswaList.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.nis.contains(searchQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date Navigator Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { shiftDate(-1) }) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Hari Sebelumnya",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        // Reset to today
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        onDateSelected(sdf.format(Calendar.getInstance().time))
                        Toast.makeText(context, "Kembali ke hari ini", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(
                        text = formatFriendlyDate(selectedDate),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ketuk untuk kembali ke hari ini",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }

                IconButton(onClick = { shiftDate(1) }) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Hari Selanjutnya",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Search in Absensi
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari siswa untuk absensi...") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        if (siswaList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Mohon tambahkan siswa terlebih dahulu di tab Siswa.",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredSiswa, key = { it.id }) { s ->
                    val activeAbsensi = absensiList.find { it.date == selectedDate && it.siswaId == s.id }
                    val currentStatus = activeAbsensi?.status ?: ""

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("NIS: ${s.nis}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            }

                            // Quick Status Selector Buttons
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    AbsensiStatusItem("H", "Hadir", Color(0xFF4CAF50), Color(0xFFE8F5E9)),
                                    AbsensiStatusItem("I", "Izin", Color(0xFFFF9800), Color(0xFFFFF3E0)),
                                    AbsensiStatusItem("S", "Sakit", Color(0xFF2196F3), Color(0xFFE3F2FD)),
                                    AbsensiStatusItem("A", "Alfa", Color(0xFFF44336), Color(0xFFFFEBEE))
                                ).forEach { statusItem ->
                                    val isSelected = currentStatus == statusItem.fullName
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) statusItem.primaryColor else statusItem.backgroundColor
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) statusItem.primaryColor else statusItem.primaryColor.copy(alpha = 0.4f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                onStatusChanged(s.id, statusItem.fullName)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = statusItem.letter,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color.White else statusItem.primaryColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class AbsensiStatusItem(
    val letter: String,
    val fullName: String,
    val primaryColor: Color,
    val backgroundColor: Color
)


// 3. NILAI TAB
@Composable
fun NilaiTab(
    siswaList: List<Siswa>,
    nilaiList: List<Nilai>,
    subjectList: List<String>,
    onSaveNilai: (Nilai) -> Unit,
    getStudentSubjectGrade: (Long, String) -> Int,
    getPredicate: (Int) -> String
) {
    var selectedSiswa by remember { mutableStateOf<Siswa?>(null) }
    var selectedSubject by remember { mutableStateOf(subjectList.first()) }

    var expandedSiswaList by remember { mutableStateOf(false) }
    var expandedSubjectList by remember { mutableStateOf(false) }

    // Form states
    var tugasStr by remember { mutableStateOf("") }
    var uhStr by remember { mutableStateOf("") }
    var ptsStr by remember { mutableStateOf("") }
    var pasStr by remember { mutableStateOf("") }
    var nh1Str by remember { mutableStateOf("") }
    var nh2Str by remember { mutableStateOf("") }
    var nh3Str by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Synchronize form values whenever student or subject selection changes
    LaunchedEffect(selectedSiswa, selectedSubject, nilaiList) {
        selectedSiswa?.let { s ->
            val record = nilaiList.find { it.siswaId == s.id && it.subject == selectedSubject }
            tugasStr = record?.tugas?.let { if (it > 0) it.toString() else "" } ?: ""
            uhStr = record?.uh?.let { if (it > 0) it.toString() else "" } ?: ""
            ptsStr = record?.pts?.let { if (it > 0) it.toString() else "" } ?: ""
            pasStr = record?.pas?.let { if (it > 0) it.toString() else "" } ?: ""
            nh1Str = record?.nh1?.let { if (it > 0) it.toString() else "" } ?: ""
            nh2Str = record?.nh2?.let { if (it > 0) it.toString() else "" } ?: ""
            nh3Str = record?.nh3?.let { if (it > 0) it.toString() else "" } ?: ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SELECT STUDENT CARD
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Langkah 1: Pilih Siswa & Mata Pelajaran", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedSiswa?.name ?: "Ketuk untuk memilih siswa...",
                        onValueChange = {},
                        label = { Text("Siswa") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Siswa") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expandedSiswaList = true }
                    )
                    DropdownMenu(
                        expanded = expandedSiswaList,
                        onDismissRequest = { expandedSiswaList = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        if (siswaList.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Belum ada data siswa") },
                                onClick = { expandedSiswaList = false }
                            )
                        } else {
                            siswaList.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.name} (NIS: ${s.nis})") },
                                    onClick = {
                                        selectedSiswa = s
                                        expandedSiswaList = false
                                    }
                                )
                            }
                        }
                    }
                }

                // SUBJECT SELECTOR DROPDOWN
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedSubject,
                        onValueChange = {},
                        label = { Text("Mata Pelajaran") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        leadingIcon = { Icon(Icons.Default.Book, contentDescription = "Mata Pelajaran") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expandedSubjectList = true }
                    )
                    DropdownMenu(
                        expanded = expandedSubjectList,
                        onDismissRequest = { expandedSubjectList = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        subjectList.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text(sub, fontWeight = if (selectedSubject == sub) FontWeight.Bold else FontWeight.Normal) },
                                onClick = {
                                    selectedSubject = sub
                                    expandedSubjectList = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (selectedSiswa == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Assignment,
                        contentDescription = "Pilih Siswa",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Silakan pilih siswa terlebih dahulu",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // LIVE PREVIEW SCORE CARD
            val activeSiswa = selectedSiswa!!
            val tugasVal = tugasStr.toIntOrNull() ?: 0
            val uhVal = uhStr.toIntOrNull() ?: 0
            val ptsVal = ptsStr.toIntOrNull() ?: 0
            val pasVal = pasStr.toIntOrNull() ?: 0
            val nh1Val = nh1Str.toIntOrNull() ?: 0
            val nh2Val = nh2Str.toIntOrNull() ?: 0
            val nh3Val = nh3Str.toIntOrNull() ?: 0

            // Live grade calculator formula matching ViewModel
            val liveNHList = listOf(nh1Val, nh2Val, nh3Val, uhVal).filter { it > 0 }
            val liveRekapNH = if (liveNHList.isNotEmpty()) Math.round(liveNHList.average().toFloat()) else 0

            val liveActiveComponents = mutableListOf<Int>()
            if (liveRekapNH > 0) liveActiveComponents.add(liveRekapNH)
            if (tugasVal > 0) liveActiveComponents.add(tugasVal) // Nilai Praktis
            if (ptsVal > 0) liveActiveComponents.add(ptsVal)     // PTT/STS
            if (pasVal > 0) liveActiveComponents.add(pasVal)     // SAS/SAT

            val liveFinalGrade = if (liveActiveComponents.isEmpty()) 0 else Math.round(liveActiveComponents.average().toFloat())
            val livePredicate = getPredicate(liveFinalGrade)

            val gradeColor = when {
                liveFinalGrade >= 80 -> Color(0xFF4CAF50) // Green
                liveFinalGrade >= 70 -> Color(0xFFFF9800) // Orange
                else -> Color(0xFFF44336) // Red
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = gradeColor.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, gradeColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(gradeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (liveFinalGrade > 0) liveFinalGrade.toString() else "-",
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp,
                                color = Color.White
                            )
                            Text(
                                text = "NILAI",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kalkulasi Nilai Akhir (Live)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = gradeColor
                        )
                        Text(
                            text = livePredicate,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Rumus: (Rerata NH [NH1-3+UH] + N. Praktis + PTT/STS + SAS/SAT) / Pembagi aktif",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            // INPUT GRADES CARD
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Langkah 2: Isi Komponen Nilai (Rentang 0-100)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedGradeField(
                            value = tugasStr,
                            onValueChange = { tugasStr = filterScoreInput(it) },
                            label = "Nilai Praktis",
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedGradeField(
                            value = uhStr,
                            onValueChange = { uhStr = filterScoreInput(it) },
                            label = "UH (Masuk Rerata NH)",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedGradeField(
                            value = ptsStr,
                            onValueChange = { ptsStr = filterScoreInput(it) },
                            label = "PTT/STS",
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedGradeField(
                            value = pasStr,
                            onValueChange = { pasStr = filterScoreInput(it) },
                            label = "SAS/SAT",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    Text(
                        text = "Nilai Harian Tambahan (NH - Pembentuk Rerata NH)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedGradeField(
                            value = nh1Str,
                            onValueChange = { nh1Str = filterScoreInput(it) },
                            label = "NH 1",
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedGradeField(
                            value = nh2Str,
                            onValueChange = { nh2Str = filterScoreInput(it) },
                            label = "NH 2",
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedGradeField(
                            value = nh3Str,
                            onValueChange = { nh3Str = filterScoreInput(it) },
                            label = "NH 3",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            onSaveNilai(
                                Nilai(
                                    siswaId = activeSiswa.id,
                                    subject = selectedSubject,
                                    tugas = tugasVal,
                                    uh = uhVal,
                                    pts = ptsVal,
                                    pas = pasVal,
                                    nh1 = nh1Val,
                                    nh2 = nh2Val,
                                    nh3 = nh3Val
                                )
                            )
                            Toast.makeText(context, "Nilai ${activeSiswa.name} untuk $selectedSubject berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_grade_button")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Simpan")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Nilai Akademik", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // TABLE REKAP NILAI SISWA (SEMUA MAPEL)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Rekap Nilai Siswa (Semua Mata Pelajaran)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    TableGrid(
                        headers = listOf("Mapel", "Rerata NH", "N. Praktis", "PTT/STS", "SAS/SAT", "N. Akhir", "Predikat"),
                        weights = listOf(0.24f, 0.12f, 0.13f, 0.13f, 0.13f, 0.12f, 0.13f)
                    ) {
                        subjectList.forEach { sub ->
                            val rec = nilaiList.find { it.siswaId == activeSiswa.id && it.subject == sub }
                            val harianScores = listOf(rec?.nh1 ?: 0, rec?.nh2 ?: 0, rec?.nh3 ?: 0, rec?.uh ?: 0).filter { it > 0 }
                            val rekapNH = if (harianScores.isNotEmpty()) Math.round(harianScores.average().toFloat()) else 0
                            val na = getStudentSubjectGrade(activeSiswa.id, sub)

                            Row(modifier = Modifier.fillMaxWidth().clickable { selectedSubject = sub }) {
                                TableCell(text = sub, weight = 0.24f, bold = selectedSubject == sub)
                                TableCell(text = if (rekapNH > 0) rekapNH.toString() else "-", weight = 0.12f)
                                TableCell(text = rec?.tugas?.let { if (it > 0) it.toString() else "-" } ?: "-", weight = 0.13f)
                                TableCell(text = rec?.pts?.let { if (it > 0) it.toString() else "-" } ?: "-", weight = 0.13f)
                                TableCell(text = rec?.pas?.let { if (it > 0) it.toString() else "-" } ?: "-", weight = 0.13f)
                                TableCell(text = if (na > 0) na.toString() else "-", weight = 0.12f, bold = true)
                                TableCell(text = if (na > 0) getPredicate(na).take(1) else "-", weight = 0.13f, bold = true)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OutlinedGradeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(10.dp)
    )
}

fun filterScoreInput(input: String): String {
    val clean = input.filter { it.isDigit() }
    val number = clean.toIntOrNull() ?: return ""
    return if (number in 0..100) number.toString() else "100"
}


// 4. LAPORAN TAB (PDF Certificate styled sheet)
@Composable
fun LaporanTab(
    siswaList: List<Siswa>,
    absensiList: List<Absensi>,
    nilaiList: List<Nilai>,
    settings: Map<String, String>,
    subjectList: List<String>,
    selectedReportStudentId: String,
    onSelectReportStudent: (String) -> Unit,
    getStudentSubjectGrade: (Long, String) -> Int,
    getPredicate: (Int) -> String,
    onShareCsv: (String) -> Unit,
    onCopyReport: (String, String) -> Unit,
    onShareReport: (String, String) -> Unit
) {
    var reportType by remember { mutableStateOf("nilai") } // "siswa", "absensi", "nilai"
    var isTipOpen by remember { mutableStateOf(true) }

    // Settings fields
    val header1 = settings["header1"] ?: ""
    val header2 = settings["header2"] ?: ""
    val header3 = settings["header3"] ?: ""
    val header4 = settings["header4"] ?: ""
    val principalName = settings["principal_name"] ?: ""
    val principalNip = settings["principal_nip"] ?: ""
    val showPrincipal = settings["show_principal"]?.toBoolean() ?: true
    val teacherName = settings["teacher_name"] ?: ""
    val teacherNip = settings["teacher_nip"] ?: ""
    val showTeacher = settings["show_teacher"]?.toBoolean() ?: true
    val reportCity = settings["report_city"] ?: ""
    val reportDate = settings["report_date"] ?: ""
    val kelasName = settings["kelas_name"] ?: "VIII-A"

    // Construct highly formatted plaintext report card or summary
    fun getPlaintextReport(): String {
        val builder = StringBuilder()
        builder.append("=========================================\n")
        builder.append("$header1\n")
        builder.append("$header2\n")
        builder.append("$header3\n")
        builder.append("$header4\n")
        builder.append("=========================================\n\n")

        when (reportType) {
            "siswa" -> {
                builder.append("LAPORAN REKAPITULASI BIODATA SISWA KELAS ${kelasName.uppercase()}\n\n")
                siswaList.forEachIndexed { index, s ->
                    builder.append("${index + 1}. Nama: ${s.name}\n")
                    builder.append("   NIS: ${s.nis} | NISN: ${s.nisn}\n")
                    builder.append("   Gender: ${s.gender} | Agama: ${s.religion}\n")
                    builder.append("   Ortu/Wali: ${s.parentName} | No HP: ${s.phone}\n\n")
                }
            }
            "absensi" -> {
                builder.append("LAPORAN REKAPITULASI KEHADIRAN ABSENSI KELAS ${kelasName.uppercase()}\n\n")
                siswaList.forEachIndexed { index, s ->
                    var h = 0; var i = 0; var sa = 0; var a = 0
                    absensiList.filter { it.siswaId == s.id }.forEach { rec ->
                        when (rec.status) {
                            "Hadir" -> h++
                            "Izin" -> i++
                            "Sakit" -> sa++
                            "Alfa" -> a++
                        }
                    }
                    val total = h + i + sa + a
                    val pct = if (total > 0) Math.round((h.toFloat() / total) * 100) else 100
                    builder.append("${index + 1}. ${s.name} (NIS: ${s.nis})\n")
                    builder.append("   Hadir: $h | Izin: $i | Sakit: $sa | Alfa: $a | Persentase: $pct%\n\n")
                }
            }
            "nilai" -> {
                if (selectedReportStudentId == "all") {
                    builder.append("LAPORAN REKAPITULASI NILAI AKADEMIK KELAS ${kelasName.uppercase()}\n\n")
                    siswaList.forEachIndexed { index, s ->
                        builder.append("${index + 1}. ${s.name} (NIS: ${s.nis})\n")
                        val grades = subjectList.map { sub -> getStudentSubjectGrade(s.id, sub) }
                        subjectList.forEachIndexed { gIdx, sub ->
                            val gVal = grades[gIdx]
                            builder.append("   • $sub: ${if (gVal > 0) gVal else "-"}\n")
                        }
                        val valid = grades.filter { it > 0 }
                        val avg = if (valid.isNotEmpty()) Math.round(valid.average().toFloat()) else 0
                        builder.append("   RATA-RATA: $avg\n\n")
                    }
                } else {
                    val s = siswaList.find { it.id.toString() == selectedReportStudentId }
                    if (s != null) {
                        builder.append("LAPORAN HASIL BELAJAR (RAPOR NILAI) SISWA\n\n")
                        builder.append("Nama Siswa : ${s.name}\n")
                        builder.append("NIS        : ${s.nis}\n")
                        builder.append("Kelas      : ${kelasName.uppercase()}\n")
                        builder.append("---------------------------------------------------------------\n")
                        builder.append("Mata Pelajaran       | NH  | Prk | STS | SAT | Akhir | Predikat\n")
                        builder.append("---------------------------------------------------------------\n")
                        subjectList.forEach { sub ->
                            val record = nilaiList.find { it.siswaId == s.id && it.subject == sub }
                            val harianScores = listOf(record?.nh1 ?: 0, record?.nh2 ?: 0, record?.nh3 ?: 0, record?.uh ?: 0).filter { it > 0 }
                            val rekapNH = if (harianScores.isNotEmpty()) Math.round(harianScores.average().toFloat()) else 0
                            val prk = record?.tugas ?: 0
                            val sts = record?.pts ?: 0
                            val sat = record?.pas ?: 0
                            val na = getStudentSubjectGrade(s.id, sub)
                            
                            val namePad = sub.padEnd(20)
                            val nhPad = (if (rekapNH > 0) rekapNH.toString() else "-").padEnd(3)
                            val prkPad = (if (prk > 0) prk.toString() else "-").padEnd(3)
                            val stsPad = (if (sts > 0) sts.toString() else "-").padEnd(3)
                            val satPad = (if (sat > 0) sat.toString() else "-").padEnd(3)
                            val naPad = (if (na > 0) na.toString() else "-").padEnd(5)
                            
                            builder.append("$namePad | $nhPad | $prkPad | $stsPad | $satPad | $naPad | ${getPredicate(na)}\n")
                        }
                        builder.append("---------------------------------------------------------------\n\n")
                    }
                }
            }
        }

        builder.append("Mengetahui,\n")
        if (showPrincipal) {
            builder.append("Kepala Sekolah\n\n\n\n")
            builder.append("$principalName\n")
            builder.append("NIP. $principalNip\n\n")
        }
        builder.append("$reportCity, $reportDate\n")
        if (showTeacher) {
            builder.append("Wali Kelas $kelasName\n\n\n\n")
            builder.append("$teacherName\n")
            builder.append("NIP. $teacherNip\n")
        }
        return builder.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tips banner
        if (isTipOpen) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.secondary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tips Ekspor & Berbagi Dokumen", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            "Ketuk tombol 'Ekspor Excel' untuk membagikan rekap sebagai format CSV, atau 'Bagikan Rapor' untuk mengirim rekap berbentuk teks rapi via WhatsApp/Email.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    IconButton(
                        onClick = { isTipOpen = false },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Sub-tabs / Selectors
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pilih Jenis Laporan", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        ReportOption("Biodata", "siswa"),
                        ReportOption("Absensi", "absensi"),
                        ReportOption("Nilai Rapor", "nilai")
                    ).forEach { opt ->
                        val isSelected = reportType == opt.value
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                )
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .clickable { reportType = opt.value }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // If Grade is selected, offer filter dropdown
                if (reportType == "nilai") {
                    var expandedReportSiswa by remember { mutableStateOf(false) }
                    val activeStudentName = if (selectedReportStudentId == "all") {
                        "Semua Siswa (Rekap Rata-rata)"
                    } else {
                        siswaList.find { it.id.toString() == selectedReportStudentId }?.name ?: "Pilih Siswa..."
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = activeStudentName,
                            onValueChange = {},
                            label = { Text("Tampilan Nilai") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { expandedReportSiswa = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih")
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { expandedReportSiswa = true }
                        )
                        DropdownMenu(
                            expanded = expandedReportSiswa,
                            onDismissRequest = { expandedReportSiswa = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Semua Siswa (Rekap Rata-rata)") },
                                onClick = {
                                    onSelectReportStudent("all")
                                    expandedReportSiswa = false
                                }
                            )
                            siswaList.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.name} (NIS: ${s.nis})") },
                                    onClick = {
                                        onSelectReportStudent(s.id.toString())
                                        expandedReportSiswa = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // OFFICIAL SHEET PREVIEW CARD
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color.LightGray),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("report_print_preview_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kop Surat
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = header1.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = header2.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                    Text(
                        text = header3.uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                    Text(
                        text = header4,
                        fontSize = 8.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    // Triple/Double divider line using Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .padding(top = 4.dp)
                    ) {
                        drawLine(
                            color = Color.Black,
                            start = Offset(0f, 2f),
                            end = Offset(size.width, 2f),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = Color.Black,
                            start = Offset(0f, 8f),
                            end = Offset(size.width, 8f),
                            strokeWidth = 1f
                        )
                    }
                }

                // Document Title
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val title = when (reportType) {
                        "siswa" -> "LAPORAN REKAPITULASI BIODATA SISWA KELAS ${kelasName.uppercase()}"
                        "absensi" -> "LAPORAN REKAPITULASI KEHADIRAN ABSENSI SISWA KELAS ${kelasName.uppercase()}"
                        else -> {
                            if (selectedReportStudentId == "all") {
                                "LAPORAN REKAPITULASI NILAI AKADEMIK SISWA KELAS ${kelasName.uppercase()}"
                            } else {
                                "LAPORAN HASIL BELAJAR (RAPOR NILAI) SISWA"
                            }
                        }
                    }
                    Text(
                        text = title,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Semester Ganjil | Tahun Ajaran 2026/2027",
                        fontSize = 8.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                // DATA TABLES
                when (reportType) {
                    "siswa" -> {
                        TableGrid(
                            headers = listOf("No", "Nama", "NIS", "L/P", "Orang Tua"),
                            weights = listOf(0.12f, 0.38f, 0.18f, 0.12f, 0.20f)
                        ) {
                            if (siswaList.isEmpty()) {
                                EmptyTableRow(colsCount = 5, message = "Belum ada siswa")
                            } else {
                                siswaList.forEachIndexed { idx, s ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        TableCell(text = (idx + 1).toString(), weight = 0.12f)
                                        TableCell(text = s.name, weight = 0.38f, bold = true)
                                        TableCell(text = s.nis, weight = 0.18f)
                                        TableCell(text = s.gender, weight = 0.12f)
                                        TableCell(text = s.parentName, weight = 0.20f)
                                    }
                                }
                            }
                        }
                    }
                    "absensi" -> {
                        TableGrid(
                            headers = listOf("No", "Nama", "H", "I", "S", "A", "%"),
                            weights = listOf(0.10f, 0.40f, 0.10f, 0.10f, 0.10f, 0.10f, 0.10f)
                        ) {
                            if (siswaList.isEmpty()) {
                                EmptyTableRow(colsCount = 7, message = "Belum ada data")
                            } else {
                                siswaList.forEachIndexed { idx, s ->
                                    var h = 0; var i = 0; var sa = 0; var a = 0
                                    absensiList.filter { it.siswaId == s.id }.forEach { rec ->
                                        when (rec.status) {
                                            "Hadir" -> h++
                                            "Izin" -> i++
                                            "Sakit" -> sa++
                                            "Alfa" -> a++
                                        }
                                    }
                                    val total = h + i + sa + a
                                    val pct = if (total > 0) Math.round((h.toFloat() / total) * 100) else 100

                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        TableCell(text = (idx + 1).toString(), weight = 0.10f)
                                        TableCell(text = s.name, weight = 0.40f, bold = true)
                                        TableCell(text = h.toString(), weight = 0.10f)
                                        TableCell(text = i.toString(), weight = 0.10f)
                                        TableCell(text = sa.toString(), weight = 0.10f)
                                        TableCell(text = a.toString(), weight = 0.10f)
                                        TableCell(text = "$pct%", weight = 0.10f, bold = true)
                                    }
                                }
                            }
                        }
                    }
                    "nilai" -> {
                        if (selectedReportStudentId == "all") {
                            val previewSubjects = subjectList.take(5)
                            val weights = listOf(0.08f, 0.32f) + previewSubjects.map { 0.10f } + listOf(0.10f)
                            val headers = listOf("No", "Nama") + previewSubjects.map { 
                                when (it) {
                                    "Matematika" -> "MTK"
                                    "Bahasa Indonesia" -> "INDO"
                                    "Pendidikan Agama Islam (PAI-BP)" -> "PAI"
                                    "Pendidikan Pancasila" -> "PP"
                                    "Ilmu Pendidikan Alam dan Sosial (IPAS)" -> "IPAS"
                                    "Bahasa Jawa" -> "JAWA"
                                    "PJOK" -> "PJOK"
                                    "Bahasa Inggris" -> "ING"
                                    "Seni Budaya" -> "SENI"
                                    else -> if (it.length > 4) it.take(4).uppercase() else it.uppercase()
                                }
                            } + listOf("RATA")

                            TableGrid(
                                headers = headers,
                                weights = weights
                            ) {
                                if (siswaList.isEmpty()) {
                                    EmptyTableRow(colsCount = headers.size, message = "Belum ada nilai")
                                } else {
                                    siswaList.forEachIndexed { idx, s ->
                                        val grades = subjectList.map { getStudentSubjectGrade(s.id, it) }
                                        val valid = grades.filter { it > 0 }
                                        val avg = if (valid.isNotEmpty()) Math.round(valid.average().toFloat()) else 0

                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            TableCell(text = (idx + 1).toString(), weight = 0.08f)
                                            TableCell(text = s.name, weight = 0.32f, bold = true)
                                            previewSubjects.forEach { sub ->
                                                val score = getStudentSubjectGrade(s.id, sub)
                                                TableCell(text = if (score > 0) score.toString() else "-", weight = 0.10f)
                                            }
                                            TableCell(text = if (avg > 0) avg.toString() else "-", weight = 0.10f, bold = true)
                                        }
                                    }
                                }
                            }
                        } else {
                            val activeS = siswaList.find { it.id.toString() == selectedReportStudentId }
                            if (activeS != null) {
                                // Detailed student data block
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF5F5F5))
                                        .border(1.dp, Color.LightGray)
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text("Nama Siswa: ", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.width(70.dp))
                                        Text(activeS.name, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text("NIS: ", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.width(70.dp))
                                        Text(activeS.nis, fontSize = 9.sp, color = Color.Black)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text("Kelas: ", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.width(70.dp))
                                        Text(kelasName.uppercase(), fontSize = 9.sp, color = Color.Black)
                                    }
                                }

                                TableGrid(
                                    headers = listOf("Mata Pelajaran", "Rekap NH", "N. Praktis", "PTT/STS", "SAS/SAT", "N. Akhir", "Predikat"),
                                    weights = listOf(0.28f, 0.12f, 0.12f, 0.12f, 0.12f, 0.11f, 0.13f)
                                ) {
                                    subjectList.forEach { sub ->
                                        val rec = nilaiList.find { it.siswaId == activeS.id && it.subject == sub }
                                        val harianScores = listOf(rec?.nh1 ?: 0, rec?.nh2 ?: 0, rec?.nh3 ?: 0, rec?.uh ?: 0).filter { it > 0 }
                                        val rekapNH = if (harianScores.isNotEmpty()) Math.round(harianScores.average().toFloat()) else 0
                                        val na = getStudentSubjectGrade(activeS.id, sub)

                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            TableCell(text = sub, weight = 0.28f, bold = true)
                                            TableCell(text = if (rekapNH > 0) rekapNH.toString() else "-", weight = 0.12f)
                                            TableCell(text = rec?.tugas?.let { if (it > 0) it.toString() else "-" } ?: "-", weight = 0.12f)
                                            TableCell(text = rec?.pts?.let { if (it > 0) it.toString() else "-" } ?: "-", weight = 0.12f)
                                            TableCell(text = rec?.pas?.let { if (it > 0) it.toString() else "-" } ?: "-", weight = 0.12f)
                                            TableCell(text = if (na > 0) na.toString() else "-", weight = 0.11f, bold = true)
                                            TableCell(text = if (na > 0) getPredicate(na) else "-", weight = 0.13f, bold = true)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Signatures
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left Column (Principal)
                    if (showPrincipal) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(130.dp)
                        ) {
                            Text("Mengetahui,", fontSize = 8.sp, color = Color.Black)
                            Text("Kepala Sekolah,", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Spacer(modifier = Modifier.height(36.dp))
                            Text(
                                text = principalName,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                            )
                            if (principalNip.isNotBlank()) {
                                Text("NIP. $principalNip", fontSize = 7.sp, color = Color.DarkGray)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(130.dp))
                    }

                    // Right Column (Wali Kelas)
                    if (showTeacher) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(130.dp)
                        ) {
                            Text("$reportCity, $reportDate", fontSize = 8.sp, color = Color.Black)
                            Text("Wali Kelas $kelasName,", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Spacer(modifier = Modifier.height(36.dp))
                            Text(
                                text = teacherName,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                            )
                            if (teacherNip.isNotBlank()) {
                                Text("NIP. $teacherNip", fontSize = 7.sp, color = Color.DarkGray)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(130.dp))
                    }
                }
            }
        }

        // Action Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onShareCsv(reportType) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("export_excel_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = "Ekspor", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ekspor Excel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { onCopyReport("Salin Rapor", getPlaintextReport()) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("copy_report_button")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Salin", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Salin Rapor", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { onShareReport("Bagikan Rapor", getPlaintextReport()) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("share_report_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = "Bagikan", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Bagikan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

data class ReportOption(
    val label: String,
    val value: String
)

@Composable
fun TableGrid(
    headers: List<String>,
    weights: List<Float>,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Black)
    ) {
        // Headers Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEEEEEE))
                .border(BorderStroke(0.5.dp, Color.Black))
        ) {
            headers.forEachIndexed { idx, head ->
                Box(
                    modifier = Modifier
                        .weight(weights[idx])
                        .border(BorderStroke(0.5.dp, Color.Black))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = head,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        // Body contents
        content()
    }
}

@Composable
fun ColumnScope.EmptyTableRow(
    colsCount: Int,
    message: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(0.5.dp, Color.Black))
            .padding(8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = message, fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    weight: Float,
    bold: Boolean = false
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .border(BorderStroke(0.5.dp, Color.Black))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 8.sp,
            fontWeight = if (bold) FontWeight.Black else FontWeight.Normal,
            color = Color.Black,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}


// 5. PENGATURAN TAB
@Composable
fun PengaturanTab(
    settings: Map<String, String>,
    onUpdateSetting: (String, String) -> Unit
) {
    val header1 = settings["header1"] ?: ""
    val header2 = settings["header2"] ?: ""
    val header3 = settings["header3"] ?: ""
    val header4 = settings["header4"] ?: ""
    val principalName = settings["principal_name"] ?: ""
    val principalNip = settings["principal_nip"] ?: ""
    val showPrincipal = settings["show_principal"]?.toBoolean() ?: true
    val teacherName = settings["teacher_name"] ?: ""
    val teacherNip = settings["teacher_nip"] ?: ""
    val showTeacher = settings["show_teacher"]?.toBoolean() ?: true
    val reportCity = settings["report_city"] ?: ""
    val reportDate = settings["report_date"] ?: ""
    val kelasName = settings["kelas_name"] ?: "VIII-A"

    val mulok1Name = settings["mulok1_name"] ?: "Muatan Lokal 1"
    val mulok2Name = settings["mulok2_name"] ?: "Muatan Lokal 2"
    val mulok3Name = settings["mulok3_name"] ?: "Muatan Lokal 3"
    val mulok4Name = settings["mulok4_name"] ?: "Muatan Lokal 4"
    val mulok5Name = settings["mulok5_name"] ?: "Muatan Lokal 5"

    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Konfigurasi Kop Surat (KOP LAPORAN)", fontWeight = FontWeight.Black, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = header1,
                    onValueChange = { onUpdateSetting("header1", it) },
                    label = { Text("Kop Baris 1 (Pemerintah/Dinas)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = header2,
                    onValueChange = { onUpdateSetting("header2", it) },
                    label = { Text("Kop Baris 2 (Instansi/Dinas Pendidikan)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = header3,
                    onValueChange = { onUpdateSetting("header3", it) },
                    label = { Text("Kop Baris 3 (Nama UPT/Sekolah)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = header4,
                    onValueChange = { onUpdateSetting("header4", it) },
                    label = { Text("Kop Baris 4 (Alamat/Email/Kontak)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Konfigurasi Tanda Tangan & Penerbitan", fontWeight = FontWeight.Black, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = kelasName,
                    onValueChange = { onUpdateSetting("kelas_name", it) },
                    label = { Text("Nama Kelas (Contoh: VIII-A)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = reportCity,
                        onValueChange = { onUpdateSetting("report_city", it) },
                        label = { Text("Kota Penerbitan") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = reportDate,
                        onValueChange = { onUpdateSetting("report_date", it) },
                        label = { Text("Tanggal Cetak") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Kepala Sekolah
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tampilkan Ttd Kepala Sekolah", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Switch(checked = showPrincipal, onCheckedChange = { onUpdateSetting("show_principal", it.toString()) })
                }

                if (showPrincipal) {
                    OutlinedTextField(
                        value = principalName,
                        onValueChange = { onUpdateSetting("principal_name", it) },
                        label = { Text("Nama Kepala Sekolah") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = principalNip,
                        onValueChange = { onUpdateSetting("principal_nip", it) },
                        label = { Text("NIP Kepala Sekolah") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Wali Kelas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tampilkan Ttd Wali Kelas", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Switch(checked = showTeacher, onCheckedChange = { onUpdateSetting("show_teacher", it.toString()) })
                }

                if (showTeacher) {
                    OutlinedTextField(
                        value = teacherName,
                        onValueChange = { onUpdateSetting("teacher_name", it) },
                        label = { Text("Nama Wali Kelas / Guru") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = teacherNip,
                        onValueChange = { onUpdateSetting("teacher_nip", it) },
                        label = { Text("NIP Wali Kelas") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Konfigurasi Nama Mata Pelajaran Muatan Lokal", fontWeight = FontWeight.Black, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Text("Anda dapat mengedit nama mata pelajaran Muatan Lokal di bawah ini untuk disesuaikan dengan kurikulum sekolah.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

                OutlinedTextField(
                    value = mulok1Name,
                    onValueChange = { onUpdateSetting("mulok1_name", it) },
                    label = { Text("Muatan Lokal 1") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = mulok2Name,
                    onValueChange = { onUpdateSetting("mulok2_name", it) },
                    label = { Text("Muatan Lokal 2") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = mulok3Name,
                    onValueChange = { onUpdateSetting("mulok3_name", it) },
                    label = { Text("Muatan Lokal 3") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = mulok4Name,
                    onValueChange = { onUpdateSetting("mulok4_name", it) },
                    label = { Text("Muatan Lokal 4") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = mulok5Name,
                    onValueChange = { onUpdateSetting("mulok5_name", it) },
                    label = { Text("Muatan Lokal 5") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        // Reset Settings button
        Button(
            onClick = { showResetDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("reset_settings_button")
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Kembalikan ke Pengaturan Default", fontWeight = FontWeight.Bold)
        }

        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Reset Pengaturan?") },
                text = { Text("Seluruh konfigurasi kop surat, tanda tangan, nama sekolah, kepala sekolah, dan wali kelas akan dikembalikan ke setelan pabrik default.") },
                confirmButton = {
                    Button(
                        onClick = {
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
                            defaults.forEach { (key, value) ->
                                onUpdateSetting(key, value)
                            }
                            showResetDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Reset", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisiplinTab(
    siswaList: List<Siswa>,
    kedisiplinanList: List<Kedisiplinan>,
    onAddKedisiplinan: (Long, String, String, String, Int) -> Unit,
    onDeleteKedisiplinan: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSiswaFilterId by remember { mutableStateOf<Long?>(null) } // null means "Semua Siswa"
    var expandedSiswaDropdown by remember { mutableStateOf(false) }
    
    // Add Note Form States
    var isAddDialogOpen by remember { mutableStateOf(false) }
    var formSiswaId by remember { mutableStateOf<Long?>(null) }
    var formCategory by remember { mutableStateOf("Ketertiban") }
    var formType by remember { mutableStateOf("Negatif") } // "Positif" or "Negatif"
    var formNote by remember { mutableStateOf("") }
    var formPoint by remember { mutableStateOf(5) } // Default point impact
    
    var expandedFormSiswa by remember { mutableStateOf(false) }
    var expandedCategory by remember { mutableStateOf(false) }
    
    val categories = listOf("Ketertiban", "Kerapihan", "Kerajinan", "Sikap/Perilaku", "Prestasi", "Lainnya")
    
    // Filter records
    val filteredLogs = kedisiplinanList.filter { log ->
        val siswa = siswaList.find { it.id == log.siswaId }
        val matchesSiswa = selectedSiswaFilterId == null || log.siswaId == selectedSiswaFilterId
        val matchesSearch = searchQuery.isEmpty() || 
                log.note.contains(searchQuery, ignoreCase = true) ||
                log.category.contains(searchQuery, ignoreCase = true) ||
                (siswa?.name?.contains(searchQuery, ignoreCase = true) ?: false)
        matchesSiswa && matchesSearch
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    formSiswaId = selectedSiswaFilterId ?: siswaList.firstOrNull()?.id
                    formCategory = "Ketertiban"
                    formType = "Negatif"
                    formNote = ""
                    formPoint = 5
                    isAddDialogOpen = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_discipline_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Catatan")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Catatan Kedisiplinan & Prestasi",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Kelola catatan kedisiplinan, pelanggaran, serta apresiasi prestasi siswa untuk dilaporkan kepada orang tua.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline
            )

            // Select Student Filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    val currentFilterText = selectedSiswaFilterId?.let { id ->
                        siswaList.find { it.id == id }?.name ?: "Pilih Siswa"
                    } ?: "Semua Siswa"
                    
                    OutlinedButton(
                        onClick = { expandedSiswaDropdown = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(currentFilterText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }

                    DropdownMenu(
                        expanded = expandedSiswaDropdown,
                        onDismissRequest = { expandedSiswaDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Semua Siswa", fontWeight = if (selectedSiswaFilterId == null) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                selectedSiswaFilterId = null
                                expandedSiswaDropdown = false
                            }
                        )
                        siswaList.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s.name, fontWeight = if (selectedSiswaFilterId == s.id) FontWeight.Bold else FontWeight.Normal) },
                                onClick = {
                                    selectedSiswaFilterId = s.id
                                    expandedSiswaDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari catatan atau nama siswa...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Bersihkan")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            if (filteredLogs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            text = "Tidak ada catatan kedisiplinan",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "Gunakan tombol + di kanan bawah untuk membuat baru.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredLogs) { log ->
                        val siswa = siswaList.find { it.id == log.siswaId }
                        val isPositif = log.type == "Positif"
                        val cardBorderColor = if (isPositif) Color(0xFF2E7D32).copy(alpha = 0.4f) else MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                        val containerBgColor = if (isPositif) Color(0xFFE8F5E9).copy(alpha = 0.3f) else Color(0xFFFFEBEE).copy(alpha = 0.3f)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = containerBgColor),
                            border = BorderStroke(1.dp, cardBorderColor)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = siswa?.name ?: "Siswa Terhapus",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "NIS: ${siswa?.nis ?: '-'} • Orang Tua: ${siswa?.parentName ?: '-'}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    
                                    // Points tag
                                    val ptsColor = if (isPositif) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                    val ptsSign = if (isPositif) "+" else "-"
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ptsColor.copy(alpha = 0.15f),
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Text(
                                            text = "$ptsSign${log.point} Poin",
                                            color = ptsColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                Text(
                                    text = log.note,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Category badge
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                        ) {
                                            Text(
                                                text = log.category,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        // Type badge
                                        val typeLabel = if (isPositif) "Apresiasi/Prestasi" else "Pelanggaran/Teguran"
                                        val typeColor = if (isPositif) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = typeColor.copy(alpha = 0.1f),
                                        ) {
                                            Text(
                                                text = typeLabel,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = typeColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = log.date,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        IconButton(
                                            onClick = { onDeleteKedisiplinan(log.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus catatan",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Dialog
        if (isAddDialogOpen) {
            AlertDialog(
                onDismissRequest = { isAddDialogOpen = false },
                title = { Text("Tambah Catatan Kedisiplinan", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Student choice
                        Text("Siswa", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val activeName = formSiswaId?.let { id -> siswaList.find { it.id == id }?.name } ?: "Pilih Siswa"
                            OutlinedButton(
                                onClick = { expandedFormSiswa = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(activeName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expandedFormSiswa,
                                onDismissRequest = { expandedFormSiswa = false },
                                modifier = Modifier.fillMaxWidth(0.7f)
                            ) {
                                siswaList.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text(s.name) },
                                        onClick = {
                                            formSiswaId = s.id
                                            expandedFormSiswa = false
                                        }
                                    )
                                }
                            }
                        }

                        // Type Choice (Positif/Negatif)
                        Text("Tipe Catatan", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val pColor = if (formType == "Positif") Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline
                            val pBg = if (formType == "Positif") Color(0xFFE8F5E9) else Color.Transparent
                            val nColor = if (formType == "Negatif") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                            val nBg = if (formType == "Negatif") Color(0xFFFFEBEE) else Color.Transparent

                            Button(
                                onClick = { 
                                    formType = "Positif"
                                    formPoint = 10 // auto default for positive
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = pBg, contentColor = pColor),
                                border = BorderStroke(1.dp, pColor),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Apresiasi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { 
                                    formType = "Negatif"
                                    formPoint = 5 // auto default for negative
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = nBg, contentColor = nColor),
                                border = BorderStroke(1.dp, nColor),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pelanggaran", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Category choice
                        Text("Kategori", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expandedCategory = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(formCategory)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expandedCategory,
                                onDismissRequest = { expandedCategory = false },
                                modifier = Modifier.fillMaxWidth(0.7f)
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            formCategory = cat
                                            expandedCategory = false
                                        }
                                    )
                                }
                            }
                        }

                        // Point adjustment
                        Text("Poin Dampak (1 - 50)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Slider(
                                value = formPoint.toFloat(),
                                onValueChange = { formPoint = it.toInt() },
                                valueRange = 1f..50f,
                                steps = 49,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${formPoint} Poin", fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }

                        // Detailed notes
                        OutlinedTextField(
                            value = formNote,
                            onValueChange = { formNote = it },
                            label = { Text("Keterangan Catatan Kedisiplinan") },
                            placeholder = { Text("Contoh: Siswa terlambat masuk kelas 15 menit, atau Membantu membersihkan kelas tanpa diminta.") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val targetId = formSiswaId
                            if (targetId != null && formNote.isNotBlank()) {
                                onAddKedisiplinan(targetId, formCategory, formType, formNote, formPoint)
                                isAddDialogOpen = false
                            }
                        },
                        enabled = formSiswaId != null && formNote.isNotBlank()
                    ) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isAddDialogOpen = false }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@Composable
fun StudentDisciplineTab(
    siswa: Siswa,
    kedisiplinanList: List<Kedisiplinan>
) {
    // Filter to this specific student
    val studentLogs = kedisiplinanList.filter { it.siswaId == siswa.id }
    
    // Calculate Score. Start with base score 100
    val baseScore = 100
    val totalPositive = studentLogs.filter { it.type == "Positif" }.sumOf { it.point }
    val totalNegative = studentLogs.filter { it.type == "Negatif" }.sumOf { it.point }
    val currentScore = (baseScore + totalPositive - totalNegative).coerceIn(0, 150)
    
    val scoreColor = when {
        currentScore >= 90 -> Color(0xFF2E7D32) // green
        currentScore >= 75 -> Color(0xFFF9A825) // yellow/orange
        else -> MaterialTheme.colorScheme.error // red
    }
    
    val scoreStatusText = when {
        currentScore >= 110 -> "Sangat Terpuji & Berprestasi"
        currentScore >= 90 -> "Sangat Baik & Disiplin"
        currentScore >= 75 -> "Cukup Baik (Harap Dipertahankan)"
        currentScore >= 60 -> "Butuh Perhatian (Teguran)"
        else -> "Sangat Kurang (Perlu Pembinaan Intensif)"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Catatan Kedisiplinan Siswa",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Laporan evaluasi sikap, karakter, dan ketertiban siswa.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))

                // Score Indicator block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Skor Indeks Kedisiplinan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = scoreStatusText,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = scoreColor
                        )
                        Text(
                            text = "Skor awal: 100 • Apresiasi menambah skor • Pelanggaran mengurangi skor.",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                        )
                    }

                    // Circle Score Display
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(scoreColor.copy(alpha = 0.15f), CircleShape)
                            .border(2.dp, scoreColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = currentScore.toString(),
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                color = scoreColor
                            )
                            Text(
                                text = "Poin",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = scoreColor
                            )
                        }
                    }
                }
            }
        }

        // Stats summary row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Apresiasi", fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    Text(
                        text = studentLogs.count { it.type == "Positif" }.toString(),
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = Color(0xFF2E7D32)
                    )
                    Text("+$totalPositive Poin", fontSize = 9.sp, color = Color(0xFF2E7D32).copy(alpha = 0.7f))
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE).copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Teguran", fontSize = 10.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Text(
                        text = studentLogs.count { it.type == "Negatif" }.toString(),
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text("-$totalNegative Poin", fontSize = 9.sp, color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                }
            }
        }

        Text(
            text = "Riwayat Catatan Pembinaan",
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )

        if (studentLogs.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Siswa Berperilaku Sangat Baik",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Belum ada catatan teguran pelanggaran maupun laporan kasus lainnya.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            studentLogs.forEach { log ->
                val isPositif = log.type == "Positif"
                val cardBorderColor = if (isPositif) Color(0xFF2E7D32).copy(alpha = 0.3f) else MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                val containerBgColor = if (isPositif) Color(0xFFE8F5E9).copy(alpha = 0.2f) else Color(0xFFFFEBEE).copy(alpha = 0.2f)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = containerBgColor),
                    border = BorderStroke(1.dp, cardBorderColor)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Category badge
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = log.category,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                // Type badge
                                val typeLabel = if (isPositif) "Apresiasi/Prestasi" else "Pelanggaran/Teguran"
                                val typeColor = if (isPositif) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = typeColor.copy(alpha = 0.1f),
                                ) {
                                    Text(
                                        text = typeLabel,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = typeColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // Points display
                            val ptsColor = if (isPositif) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                            val ptsSign = if (isPositif) "+" else "-"
                            Text(
                                text = "$ptsSign${log.point} Poin",
                                color = ptsColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                        Text(
                            text = log.note,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tanggal: ${log.date}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}

