package com.example.gradetrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gradetrack.data.entity.Assessment
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.data.entity.Goal
import com.example.gradetrack.data.entity.Semester
import com.example.gradetrack.data.entity.Student
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("SELECT * FROM students WHERE student_id = :studentId")
    fun getStudentById(studentId: Int): Flow<Student?>

    @Query("SELECT * FROM students")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT student_id FROM students WHERE email = :email AND password = :password")
    suspend fun authenticateStudent(email: String, password: String): Int?
}

@Dao
interface SemesterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemester(semester: Semester): Long

    @Update
    suspend fun updateSemester(semester: Semester)

    @Delete
    suspend fun deleteSemester(semester: Semester)

    @Query("SELECT * FROM semesters WHERE student_id = :studentId ORDER BY year ASC, semester_name ASC")
    fun getSemestersForStudent(studentId: Int): Flow<List<Semester>>
}

@Dao
interface CourseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course): Long

    @Update
    suspend fun updateCourse(course: Course)

    @Delete
    suspend fun deleteCourse(course: Course)

    @Query("SELECT * FROM courses WHERE semester_id = :semesterId")
    fun getCoursesForSemester(semesterId: Int): Flow<List<Course>>

    @Query("SELECT * FROM courses INNER JOIN semesters ON courses.semester_id = semesters.semester_id WHERE semesters.student_id = :studentId")
    fun getAllCoursesForStudent(studentId: Int): Flow<List<Course>>
}

@Dao
interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal): Long

    @Update
    suspend fun updateGoal(goal: Goal)

    @Delete
    suspend fun deleteGoal(goal: Goal)

    @Query("SELECT * FROM goals WHERE student_id = :studentId AND semester_id = :semesterId LIMIT 1")
    fun getGoalForSemester(studentId: Int, semesterId: Int): Flow<Goal?>
}

@Dao
interface AssessmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: Assessment): Long

    @Update
    suspend fun updateAssessment(assessment: Assessment)

    @Delete
    suspend fun deleteAssessment(assessment: Assessment)

    @Query("SELECT * FROM assessments WHERE course_id = :courseId")
    fun getAssessmentsForCourse(courseId: Int): Flow<List<Assessment>>
}
