package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.CashTx
import com.example.data.Payment
import com.example.data.SchoolFinanceDatabase
import com.example.data.SchoolFinanceRepository
import com.example.data.Student
import com.example.data.User
import com.example.util.CsvExportUtil
import com.example.util.NotificationUtil
import com.example.util.PdfReceiptGenerator
import com.example.util.SecurityUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class Screen {
    object Login : Screen()
    object Dashboard : Screen()
    object Students : Screen()
    object SPPPayments : Screen()
    object CashFlow : Screen()
    object UserManagement : Screen()
}

data class SyncState(
    val status: String = "SINKRON", // "SINKRON", "MENYINKRONKAN...", "OFFLINE"
    val lastSyncTime: String = "Baru saja",
    val backupCount: Int = 12
)

class SchoolFinanceViewModel(application: Application) : AndroidViewModel(application) {

    // Initialize Database
    private val database = Room.databaseBuilder(
        application,
        SchoolFinanceDatabase::class.java,
        "school_finance_v1.db"
    )
        .fallbackToDestructiveMigration()
        .build()

    private val repository = SchoolFinanceRepository(database.dao())

    // UI Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Login)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Dark Mode Local Setting
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Auth State
    private val _loggedInUser = MutableStateFlow<User?>(null)
    val loggedInUser: StateFlow<User?> = _loggedInUser.asStateFlow()

    // Login inputs / errors helpers
    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Sync state
    private val _syncState = MutableStateFlow(SyncState())
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    // Live Room Data Streams
    val students: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cashFlows: StateFlow<List<CashTx>> = repository.allCashTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Seed initial mock data securely on first setup
        viewModelScope.launch {
            if (repository.getUsersCount() == 0) {
                seedInitialSchoolData()
            }
        }
    }

    private suspend fun seedInitialSchoolData() {
        // Seed multi-users
        // PIN '1234' for Admin, '5678' for principal
        repository.insertUser(User(username = "admin", name = "Hendra Herdiansyah (Staf TU)", role = "Staf Admin", pinHash = SecurityUtil.hashSHA256("1234")))
        repository.insertUser(User(username = "kepsek", name = "Drs. H. Mulyana (Kepsek)", role = "Kepala Sekolah", pinHash = SecurityUtil.hashSHA256("5678")))

        // Seed students
        val stud1 = Student(nis = "260101", name = "Ade Fitria Ningrum", grade = "XII - Farmasi Klinis", parentPhone = "082119491110", parentName = "Bapak Hermawan", monthlySppAmount = 250000.0)
        val stud2 = Student(nis = "260102", name = "Budi Gunawan", grade = "X - Teknik Sepeda Motor", parentPhone = "089876543210", parentName = "Bapak Toto", monthlySppAmount = 200000.0)
        val stud3 = Student(nis = "260103", name = "Citra Kirana", grade = "XI - Asisten Keperawatan", parentPhone = "081233445566", parentName = "Ibu Lilis", monthlySppAmount = 250000.0)
        val stud4 = Student(nis = "260104", name = "Dedi Kusnadi", grade = "XII - Teknik Komputer Jaringan", parentPhone = "085712341234", parentName = "Bapak Cecep", monthlySppAmount = 220000.0)

        val s1Id = repository.insertStudent(stud1).toInt()
        val s2Id = repository.insertStudent(stud2).toInt()
        val s3Id = repository.insertStudent(stud3).toInt()
        val s4Id = repository.insertStudent(stud4).toInt()

        // Seed some SPP Payments (Already paid)
        val timeNow = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        val p1 = Payment(
            studentId = s1Id,
            studentNis = "260101",
            studentName = "Ade Fitria Ningrum",
            month = "April 2026",
            amount = 250000.0,
            dateMillis = timeNow - (2 * oneDay),
            isPaid = true,
            invoiceNumber = SecurityUtil.generateInvoiceNumber(),
            bankRef = "BNI VA-988220101",
            encryptPayload = SecurityUtil.generatePaymentSignature("260101", "INV-X01", 250000.0)
        )
        val p2 = Payment(
            studentId = s2Id,
            studentNis = "260102",
            studentName = "Budi Gunawan",
            month = "April 2026",
            amount = 200000.0,
            dateMillis = timeNow - (5 * oneDay),
            isPaid = true,
            invoiceNumber = SecurityUtil.generateInvoiceNumber(),
            bankRef = "KAS TUNAI",
            encryptPayload = SecurityUtil.generatePaymentSignature("260102", "INV-X02", 200000.0)
        )
        val p3 = Payment(
            studentId = s3Id,
            studentNis = "260103",
            studentName = "Citra Kirana",
            month = "Mei 2026",
            amount = 250000.0,
            dateMillis = timeNow - oneDay,
            isPaid = true,
            invoiceNumber = SecurityUtil.generateInvoiceNumber(),
            bankRef = "BCA VA-390103001",
            encryptPayload = SecurityUtil.generatePaymentSignature("260103", "INV-X03", 250000.0)
        )

        repository.insertPayment(p1)
        repository.insertPayment(p2)
        repository.insertPayment(p3)

        // Seed cash transactions
        repository.insertCashTx(CashTx(type = "INCOME", category = "SPP", amount = 250000.0, dateMillis = timeNow - (2 * oneDay), description = "SPP Ade Fitria Ningrum - April 2026", operatorName = "System"))
        repository.insertCashTx(CashTx(type = "INCOME", category = "SPP", amount = 200000.0, dateMillis = timeNow - (5 * oneDay), description = "SPP Budi Gunawan - April 2026", operatorName = "System"))
        repository.insertCashTx(CashTx(type = "INCOME", category = "SPP", amount = 250000.0, dateMillis = timeNow - oneDay, description = "SPP Citra Kirana - Mei 2026", operatorName = "System"))
        repository.insertCashTx(CashTx(type = "INCOME", category = "BOS", amount = 12500000.0, dateMillis = timeNow - (4 * oneDay), description = "Penerimaan Dana BOS Tw 1", operatorName = "System"))
        
        repository.insertCashTx(CashTx(type = "EXPENSE", category = "Peralatan", amount = 850000.0, dateMillis = timeNow - (3 * oneDay), description = "Pembelian ATK & Kertas Cetak PDF TU", operatorName = "System"))
        repository.insertCashTx(CashTx(type = "EXPENSE", category = "Gaji", amount = 3000000.0, dateMillis = timeNow - (2 * oneDay), description = "Insentif Staf TU Juni", operatorName = "System"))
        repository.insertCashTx(CashTx(type = "EXPENSE", category = "Operasional", amount = 1200000.0, dateMillis = timeNow - oneDay, description = "Pemeliharaan AC Ruang Guru", operatorName = "System"))
    }

    // Navigation trigger
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // Authentication Logic
    fun login(username: String, pin: String): Boolean {
        _loginError.value = null
        if (username.isBlank() || pin.isBlank()) {
            _loginError.value = "Username dan PIN tidak boleh kosong!"
            return false
        }

        var success = false
        // Make it a simple blocking check for immediate lock resolution
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null) {
                val inputHash = SecurityUtil.hashSHA256(pin)
                if (user.pinHash == inputHash) {
                    _loggedInUser.value = user
                    _currentScreen.value = Screen.Dashboard
                    _loginError.value = null
                    success = true
                } else {
                    _loginError.value = "PIN yang anda masukkan salah!"
                }
            } else {
                _loginError.value = "Username tidak terdaftar!"
            }
        }
        return success
    }

    fun logout() {
        _loggedInUser.value = null
        _currentScreen.value = Screen.Login
    }

    // Student administration
    fun addStudent(nis: String, name: String, grade: String, parentName: String, parentPhone: String, monthlySppAmount: Double) {
        viewModelScope.launch {
            val s = Student(
                nis = nis,
                name = name,
                grade = grade,
                parentPhone = parentPhone,
                parentName = parentName,
                monthlySppAmount = monthlySppAmount
            )
            repository.insertStudent(s)
            triggerCloudSync("Tambah Siswa: $name")
        }
    }

    fun deleteStudent(studentId: Int) {
        viewModelScope.launch {
            repository.deleteStudentById(studentId)
            triggerCloudSync("Hapus ID Siswa: $studentId")
        }
    }

    // SPP Payments Recording with bank simulation and encryption
    fun recordSppPayment(
        studentId: Int,
        nis: String,
        studentName: String,
        grade: String,
        month: String,
        amount: Double,
        bankName: String, // "Tunai", "BNI", "BCA", "BRI", "Mandiri"
        operatorName: String
    ) {
        viewModelScope.launch {
            val invoiceNo = SecurityUtil.generateInvoiceNumber()
            val isBank = bankName != "Tunai"
            val bankRef = if (isBank) {
                "$bankName VA-" + SecurityUtil.generateVirtualAccount(nis, bankName)
            } else {
                "KAS TUNAI"
            }

            // High security cryptographic payload generation demonstrating integrity audit
            val signature = SecurityUtil.generatePaymentSignature(nis, invoiceNo, amount)

            val p = Payment(
                studentId = studentId,
                studentNis = nis,
                studentName = studentName,
                month = month,
                amount = amount,
                dateMillis = System.currentTimeMillis(),
                isPaid = true,
                invoiceNumber = invoiceNo,
                bankRef = bankRef,
                encryptPayload = signature
            )

            // Insert into local records
            repository.insertPayment(p)

            // Auto write onto School Cashflow automatically!
            val cashTx = CashTx(
                type = "INCOME",
                category = "SPP",
                amount = amount,
                dateMillis = System.currentTimeMillis(),
                description = "SPP $studentName - $month ($invoiceNo)",
                operatorName = operatorName
            )
            repository.insertCashTx(cashTx)

            triggerCloudSync("Verifikasi Bayar: SPP $studentName ($month)")
        }
    }

    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            repository.deletePaymentById(payment.id)
            // Note: Keep Cash ledger for safety or remove if desired. We only delete payment details.
            triggerCloudSync("Hapus Log SPP: ${payment.invoiceNumber}")
        }
    }

    // Routine Expenditure & Cashflow adjustments
    fun recordCashTransaction(
        type: String, // "INCOME" or "EXPENSE"
        category: String,
        amount: Double,
        description: String,
        operatorName: String
    ) {
        viewModelScope.launch {
            val tx = CashTx(
                type = type,
                category = category,
                amount = amount,
                dateMillis = System.currentTimeMillis(),
                description = description,
                operatorName = operatorName
            )
            repository.insertCashTx(tx)
            triggerCloudSync("Input Kas: $type - $category")
        }
    }

    fun deleteCashTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteCashTxById(id)
            triggerCloudSync("Hapus Item Kas: ID $id")
        }
    }

    // WhatsApp Dispatch
    fun sendWhatsAppNotification(
        context: android.content.Context,
        studentName: String,
        nis: String,
        parentName: String,
        parentPhone: String,
        month: String,
        amount: Double,
        invoiceNo: String = "PENDING_VA",
        isPaidNotification: Boolean = false,
        securityCode: String = ""
    ) {
        val message = if (isPaidNotification) {
            NotificationUtil.createReceiptMessage(
                parentName = parentName,
                studentName = studentName,
                nis = nis,
                month = month,
                amount = amount,
                invoiceNo = invoiceNo,
                dateString = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale("id", "ID")).format(Date()),
                secCode = securityCode
            )
        } else {
            val dummyVa = SecurityUtil.generateVirtualAccount(nis, "BNI")
            NotificationUtil.createBillingMessage(
                parentName = parentName,
                studentName = studentName,
                nis = nis,
                month = month,
                amount = amount,
                invoiceNo = invoiceNo.ifBlank { "INV/" + System.currentTimeMillis() % 100000 },
                vaNumber = dummyVa
            )
        }

        NotificationUtil.launchWhatsApp(context, parentPhone, message)
    }

    // PDF receipt auto generation
    fun printReceiptPdf(context: android.content.Context, payment: Payment, operatorName: String) {
        PdfReceiptGenerator.createAndOpenReceiptPdf(
            context = context,
            studentName = payment.studentName,
            studentNis = payment.studentNis,
            grade = "XII - Farmasi (TU)", // Fallback grade or check from UI
            month = payment.month,
            amount = payment.amount,
            invoiceNo = payment.invoiceNumber,
            dateMillis = payment.dateMillis,
            bankRef = payment.bankRef,
            securityCode = payment.encryptPayload ?: "SEC-X8E9B12",
            operatorName = operatorName
        )
    }

    // Microsoft Excel Export Utilities
    fun exportSppPaymentsExcel(context: android.content.Context) {
        exportSppPaymentsExcelWithData(context, payments.value)
    }

    fun exportSppPaymentsExcelWithData(context: android.content.Context, list: List<Payment>) {
        CsvExportUtil.exportPaymentsToExcel(context, list)
    }

    fun exportCashLedgerExcel(context: android.content.Context) {
        exportCashLedgerExcelWithData(context, cashFlows.value)
    }

    fun exportCashLedgerExcelWithData(context: android.content.Context, list: List<CashTx>) {
        CsvExportUtil.exportCashFlowToExcel(context, list)
    }

    // Cloud Backup Integration Simulation
    private fun triggerCloudSync(actionLabel: String) {
        viewModelScope.launch {
            _syncState.value = SyncState(status = "MENYINKRONKAN...", lastSyncTime = "Sedang menyinkronkan...", backupCount = _syncState.value.backupCount)
            kotlinx.coroutines.delay(1200) // Realistic transfer speed
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            _syncState.value = SyncState(
                status = "SINKRON",
                lastSyncTime = "Berhasil: ${sdf.format(Date())} (${actionLabel})",
                backupCount = _syncState.value.backupCount + 1
            )
        }
    }

    fun forceManualCloudSync() {
        triggerCloudSync("Sinkronisasi Manual Operator")
    }
}
