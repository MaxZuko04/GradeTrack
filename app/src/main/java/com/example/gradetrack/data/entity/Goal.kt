package com.example.gradetrack.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(
    tableName = "goals",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["student_id"],
            childColumns = ["student_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Semester::class,
            parentColumns = ["semester_id"],
            childColumns = ["semester_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("student_id"), Index("semester_id")]
)
@Serializable
data class Goal(
    @PrimaryKey(autoGenerate = true)
    @SerialName("goal_id")
    @ColumnInfo(name = "goal_id") val goalId: Int = 0,
    @SerialName("student_id")
    @ColumnInfo(name = "student_id") val studentId: Int,
    @SerialName("semester_id")
    @ColumnInfo(name = "semester_id") val semesterId: Int,
    @SerialName("target_gpa")
    @ColumnInfo(name = "target_gpa") val targetGpa: Float
)
