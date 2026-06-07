package com.example.data

import kotlinx.coroutines.flow.Flow

class SchoolFinanceRepository(private val dao: SchoolFinanceDao) {
    val allUsers: Flow<List<User>> = dao.getAllUsers()
    val allStudents: Flow<List<Student>> = dao.getAllStudents()
    val allPayments: Flow<List<Payment>> = dao.getAllPayments()
    val allCashTransactions: Flow<List<CashTx>> = dao.getAllCashTransactions()

    suspend fun getUserByUsername(username: String): User? = dao.getUserByUsername(username)
    suspend fun getUsersCount(): Int = dao.getUsersCount()
    suspend fun insertUser(user: User) = dao.insertUser(user)

    suspend fun getStudentById(id: Int): Student? = dao.getStudentById(id)
    suspend fun insertStudent(student: Student): Long = dao.insertStudent(student)
    suspend fun updateStudent(student: Student) = dao.updateStudent(student)
    suspend fun deleteStudentById(id: Int) = dao.deleteStudentById(id)

    fun getPaymentsForStudent(studentId: Int): Flow<List<Payment>> = dao.getPaymentsForStudent(studentId)
    suspend fun insertPayment(payment: Payment): Long = dao.insertPayment(payment)
    suspend fun updatePayment(payment: Payment) = dao.updatePayment(payment)
    suspend fun deletePaymentById(id: Int) = dao.deletePaymentById(id)

    suspend fun insertCashTx(cashTx: CashTx): Long = dao.insertCashTx(cashTx)
    suspend fun deleteCashTxById(id: Int) = dao.deleteCashTxById(id)
}
