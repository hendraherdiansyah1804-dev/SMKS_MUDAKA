package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nis: String,
    val name: String,
    val grade: String,
    val parentPhone: String,
    val parentName: String,
    val monthlySppAmount: Double
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentNis: String,
    val studentName: String,
    val month: String, // e.g., "Januari 2026", "Februari 2026"
    val amount: Double,
    val dateMillis: Long,
    val isPaid: Boolean,
    val invoiceNumber: String,
    val bankRef: String? = null,
    val encryptPayload: String? = null // Secure payload verifying authenticity
)

@Entity(tableName = "cash_txs")
data class CashTx(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String, // "SPP", "Uang Kas", "BOS", "Peralatan", "Gaji", "Operasional"
    val amount: Double,
    val dateMillis: Long,
    val description: String,
    val operatorName: String
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val name: String,
    val role: String, // "Kepala Sekolah", "Staf Admin"
    val pinHash: String
)

@Dao
interface SchoolFinanceDao {
    // Users
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUsersCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // Students
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: Int): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Update
    suspend fun updateStudent(student: Student)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: Int)

    // Payments
    @Query("SELECT * FROM payments ORDER BY dateMillis DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE studentId = :studentId ORDER BY dateMillis DESC")
    fun getPaymentsForStudent(studentId: Int): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long

    @Update
    suspend fun updatePayment(payment: Payment)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deletePaymentById(id: Int)

    // Cash Transactions
    @Query("SELECT * FROM cash_txs ORDER BY dateMillis DESC")
    fun getAllCashTransactions(): Flow<List<CashTx>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashTx(cashTx: CashTx): Long

    @Query("DELETE FROM cash_txs WHERE id = :id")
    suspend fun deleteCashTxById(id: Int)
}

@Database(entities = [Student::class, Payment::class, CashTx::class, User::class], version = 1, exportSchema = false)
abstract class SchoolFinanceDatabase : RoomDatabase() {
    abstract fun dao(): SchoolFinanceDao
}
