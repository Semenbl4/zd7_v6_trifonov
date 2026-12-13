package com.example.zd7_v6_trifonov.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val studentId: Long = 0,
    val fullName: String,
    val groupName: String,
    val course: Int,
    val birthDate: String,
    val photoUrl: String
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val teacherId: Long = 0,
    val fullName: String,
    val annualHours: Int
)

@Entity(tableName = "specialties")
data class SpecialtyEntity(
    @PrimaryKey val specialtyId: String,
    val name: String
)

@Entity(tableName = "student_specialty_cross_ref", primaryKeys = ["studentId", "specialtyId"])
data class StudentSpecialtyCrossRef(
    val studentId: Long,
    val specialtyId: String,
    val isBudget: Boolean
)

@Entity(tableName = "teacher_specialty_cross_ref", primaryKeys = ["teacherId", "specialtyId"])
data class TeacherSpecialtyCrossRef(
    val teacherId: Long,
    val specialtyId: String
)

data class SpecialtyStudentCount(
    val specialtyId: String,
    val specialtyName: String,
    val studentCount: Int
)