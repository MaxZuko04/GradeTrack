package com.example.gradetrack.data.repository

import com.example.gradetrack.data.entity.Assessment
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.data.entity.Goal
import com.example.gradetrack.data.entity.Semester
import com.example.gradetrack.data.entity.Student
import com.example.gradetrack.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class GradeTrackRepository {

    private val postgrest = SupabaseClient.client.postgrest

    fun getAllStudents(): Flow<List<Student>> = flow {
        emit(withContext(Dispatchers.IO) {
            postgrest["students"].select().decodeList<Student>()
        })
    }

    fun getStudentById(studentId: Int): Flow<Student?> = flow {
        emit(withContext(Dispatchers.IO) {
            postgrest["students"].select {
                filter {
                    Student::studentId eq studentId
                }
            }.decodeSingleOrNull<Student>()
        })
    }

    suspend fun insertStudent(student: Student): Long = withContext(Dispatchers.IO) {
        val result = postgrest["students"].insert(student) {
            select()
        }.decodeSingle<Student>()
        result.studentId.toLong()
    }

    suspend fun updateStudent(student: Student) = withContext(Dispatchers.IO) {
        postgrest["students"].update(student) {
            filter {
                Student::studentId eq student.studentId
            }
        }
    }

    suspend fun deleteStudent(student: Student) = withContext(Dispatchers.IO) {
        postgrest["students"].delete {
            filter {
                Student::studentId eq student.studentId
            }
        }
    }

    fun getSemestersForStudent(studentId: Int): Flow<List<Semester>> = flow {
        emit(withContext(Dispatchers.IO) {
            postgrest["semesters"].select {
                filter {
                    Semester::studentId eq studentId
                }
            }.decodeList<Semester>()
        })
    }

    suspend fun insertSemester(semester: Semester): Long = withContext(Dispatchers.IO) {
        val result = postgrest["semesters"].insert(semester) {
            select()
        }.decodeSingle<Semester>()
        result.semesterId.toLong()
    }

    suspend fun updateSemester(semester: Semester) = withContext(Dispatchers.IO) {
        postgrest["semesters"].update(semester) {
            filter {
                Semester::semesterId eq semester.semesterId
            }
        }
    }

    suspend fun deleteSemester(semester: Semester) = withContext(Dispatchers.IO) {
        postgrest["semesters"].delete {
            filter {
                Semester::semesterId eq semester.semesterId
            }
        }
    }

    fun getCoursesForSemester(semesterId: Int): Flow<List<Course>> = flow {
        emit(withContext(Dispatchers.IO) {
            postgrest["courses"].select {
                filter {
                    Course::semesterId eq semesterId
                }
            }.decodeList<Course>()
        })
    }

    fun getAllCoursesForStudent(studentId: Int): Flow<List<Course>> = flow {
        emit(withContext(Dispatchers.IO) {
            val semesterIds = postgrest["semesters"].select {
                filter {
                    Semester::studentId eq studentId
                }
            }.decodeList<Semester>().map { it.semesterId }
            
            if (semesterIds.isEmpty()) {
                emptyList<Course>()
            } else {
                postgrest["courses"].select {
                    filter {
                        Course::semesterId isIn semesterIds
                    }
                }.decodeList<Course>()
            }
        })
    }

    suspend fun insertCourse(course: Course): Long = withContext(Dispatchers.IO) {
        val result = postgrest["courses"].insert(course) {
            select()
        }.decodeSingle<Course>()
        result.courseId.toLong()
    }

    suspend fun updateCourse(course: Course) = withContext(Dispatchers.IO) {
        postgrest["courses"].update(course) {
            filter {
                Course::courseId eq course.courseId
            }
        }
    }

    suspend fun deleteCourse(course: Course) = withContext(Dispatchers.IO) {
        postgrest["courses"].delete {
            filter {
                Course::courseId eq course.courseId
            }
        }
    }

    fun getGoalForSemester(studentId: Int, semesterId: Int): Flow<Goal?> = flow {
        emit(withContext(Dispatchers.IO) {
            postgrest["goals"].select {
                filter {
                    Goal::studentId eq studentId
                    Goal::semesterId eq semesterId
                }
            }.decodeSingleOrNull<Goal>()
        })
    }

    suspend fun insertGoal(goal: Goal): Long = withContext(Dispatchers.IO) {
        val result = postgrest["goals"].insert(goal) {
            select()
        }.decodeSingle<Goal>()
        result.goalId.toLong()
    }

    suspend fun updateGoal(goal: Goal) = withContext(Dispatchers.IO) {
        postgrest["goals"].update(goal) {
            filter {
                Goal::goalId eq goal.goalId
            }
        }
    }

    suspend fun updateGoal(studentId: Int, semesterId: Int, targetGpa: Float) = withContext(Dispatchers.IO) {
        postgrest["goals"].update({
            Goal::targetGpa setTo targetGpa
        }) {
            filter {
                Goal::studentId eq studentId
                Goal::semesterId eq semesterId
            }
        }
    }

    suspend fun deleteGoal(goal: Goal) = withContext(Dispatchers.IO) {
        postgrest["goals"].delete {
            filter {
                Goal::goalId eq goal.goalId
            }
        }
    }

    fun getAssessmentsForCourse(courseId: Int): Flow<List<Assessment>> = flow {
        emit(withContext(Dispatchers.IO) {
            postgrest["assessments"].select {
                filter {
                    Assessment::courseId eq courseId
                }
            }.decodeList<Assessment>()
        })
    }

    suspend fun insertAssessment(assessment: Assessment): Long = withContext(Dispatchers.IO) {
        val result = postgrest["assessments"].insert(assessment) {
            select()
        }.decodeSingle<Assessment>()
        result.assessmentId.toLong()
    }

    suspend fun updateAssessment(assessment: Assessment) = withContext(Dispatchers.IO) {
        postgrest["assessments"].update(assessment) {
            filter {
                Assessment::assessmentId eq assessment.assessmentId
            }
        }
    }

    suspend fun deleteAssessment(assessment: Assessment) = withContext(Dispatchers.IO) {
        postgrest["assessments"].delete {
            filter {
                Assessment::assessmentId eq assessment.assessmentId
            }
        }
    }

    suspend fun authenticateStudent(email: String, password: String): Int? = withContext(Dispatchers.IO) {
        val student = postgrest["students"].select {
            filter {
                Student::email eq email
                Student::password eq password
            }
        }.decodeSingleOrNull<Student>()
        student?.studentId
    }
}
