package com.example.gradetrack.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(
    tableName = "semesters",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["student_id"],
            childColumns = ["student_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("student_id")]
)
@Serializable
data class Semester(
    @PrimaryKey(autoGenerate = true)
    @SerialName("semester_id")
    @ColumnInfo(name = "semester_id") val semesterId: Int = 0,
    @SerialName("student_id")
    @ColumnInfo(name = "student_id") val studentId: Int,
    @SerialName("semester_name")
    @ColumnInfo(name = "semester_name") val semesterName: String,
    @SerialName("year")
    val year: Int
)
