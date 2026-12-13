package com.example.zd7_v6_trifonov.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CollegeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTeacher(teacher: TeacherEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertStudentSpecialty(crossRef: StudentSpecialtyCrossRef): Long

    @Update
    fun updateStudent(student: StudentEntity)

    @Update
    fun updateTeacher(teacher: TeacherEntity)

    @Delete
    fun deleteStudent(student: StudentEntity)

    @Delete
    fun deleteTeacher(teacher: TeacherEntity)

    @Query("SELECT * FROM students WHERE fullName LIKE :query OR groupName LIKE :query")
    fun searchStudents(query: String): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE groupName = :groupName")
    fun getStudentsByGroup(groupName: String): Flow<List<StudentEntity>>

    @Query("""
        SELECT s.specialtyId, s.name AS specialtyName, COUNT(ref.studentId) AS studentCount 
        FROM specialties s 
        LEFT JOIN student_specialty_cross_ref ref ON s.specialtyId = ref.specialtyId 
        GROUP BY s.specialtyId
    """)
    fun getSpecialtyStudentCounts(): Flow<List<SpecialtyStudentCount>>

    @Query("SELECT isBudget FROM student_specialty_cross_ref WHERE studentId = :studentId")
    fun getStudentSubscriptions(studentId: Long): List<Boolean>

    @Query("SELECT * FROM teachers")
    fun getAllTeachers(): Flow<List<TeacherEntity>>
}