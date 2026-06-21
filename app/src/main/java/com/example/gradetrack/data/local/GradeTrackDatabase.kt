package com.example.gradetrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.gradetrack.data.entity.Assessment
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.data.entity.Goal
import com.example.gradetrack.data.entity.Semester
import com.example.gradetrack.data.entity.Student
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Student::class, Semester::class, Course::class, Goal::class, Assessment::class],
    version = 3,
    exportSchema = false
)
abstract class GradeTrackDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun semesterDao(): SemesterDao
    abstract fun courseDao(): CourseDao
    abstract fun goalDao(): GoalDao
    abstract fun assessmentDao(): AssessmentDao

    companion object {
        @Volatile
        private var INSTANCE: GradeTrackDatabase? = null

        fun getDatabase(context: Context): GradeTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GradeTrackDatabase::class.java,
                    "gradetrack_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val database = getDatabase(context)
                    prepopulateDatabase(database)
                }
            }

            private suspend fun prepopulateDatabase(db: GradeTrackDatabase) {
                val studentDao = db.studentDao()
                val semesterDao = db.semesterDao()
                val courseDao = db.courseDao()
                val goalDao = db.goalDao()

                // 1. Inject Student
                val studentId = studentDao.insertStudent(
                    Student(
                        name = "Roxane Fairuz",
                        email = "roxane@student.edu",
                        password = "password123",
                        program = "Bachelor of IT",
                        matricNo = "BI23110278"
                    )
                ).toInt()

                // 2. Inject Semesters
                semesterDao.insertSemester(
                    Semester(studentId = studentId, semesterName = "Semester 3", year = 2)
                )
                val sem4Id = semesterDao.insertSemester(
                    Semester(studentId = studentId, semesterName = "Semester 4", year = 2)
                ).toInt()

                // 3. Inject Courses for Semester 4
                courseDao.insertCourse(
                    Course(
                        semesterId = sem4Id,
                        courseName = "Mobile Apps Dev",
                        courseCode = "KK35403",
                        creditHours = 3,
                        grade = "A",
                        gradePoint = 4.0f
                    )
                )
                courseDao.insertCourse(
                    Course(
                        semesterId = sem4Id,
                        courseName = "UI/UX Design",
                        courseCode = "KK34502",
                        creditHours = 3,
                        grade = "A-",
                        gradePoint = 3.7f
                    )
                )
                courseDao.insertCourse(
                    Course(
                        semesterId = sem4Id,
                        courseName = "Finance",
                        courseCode = "KK33401",
                        creditHours = 3,
                        grade = "B+",
                        gradePoint = 3.3f
                    )
                )
                courseDao.insertCourse(
                    Course(
                        semesterId = sem4Id,
                        courseName = "Data Structures",
                        courseCode = "KK32301",
                        creditHours = 3,
                        grade = "A-",
                        gradePoint = 3.7f
                    )
                )

                // 4. Inject Goal for Semester 4
                goalDao.insertGoal(
                    Goal(
                        studentId = studentId,
                        semesterId = sem4Id,
                        targetGpa = 3.80f
                    )
                )
            }
        }
    }
}
