package com.example.gradetrack.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(
    tableName = "courses",
    foreignKeys = [
        ForeignKey(
            entity = Semester::class,
            parentColumns = ["semester_id"],
            childColumns = ["semester_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("semester_id")]
)
@Serializable
data class Course(
    @PrimaryKey(autoGenerate = true)
    @SerialName("course_id")
    @ColumnInfo(name = "course_id") val courseId: Int = 0,
    @SerialName("semester_id")
    @ColumnInfo(name = "semester_id") val semesterId: Int,
    @SerialName("course_name")
    @ColumnInfo(name = "course_name") val courseName: String,
    @SerialName("course_code")
    @ColumnInfo(name = "course_code") val courseCode: String,
    @SerialName("credit_hours")
    @ColumnInfo(name = "credit_hours") val creditHours: Int,
    @SerialName("grade")
    val grade: String,
    @SerialName("grade_point")
    @ColumnInfo(name = "grade_point") val gradePoint: Float
)
