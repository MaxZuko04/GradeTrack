package com.example.gradetrack.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(
    tableName = "assessments",
    foreignKeys = [
        ForeignKey(
            entity = Course::class,
            parentColumns = ["course_id"],
            childColumns = ["course_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("course_id")]
)
@Serializable
data class Assessment(
    @PrimaryKey(autoGenerate = true)
    @SerialName("assessment_id")
    @ColumnInfo(name = "assessment_id") val assessmentId: Int = 0,
    @SerialName("course_id")
    @ColumnInfo(name = "course_id") val courseId: Int,
    @SerialName("title")
    val title: String,
    @SerialName("score_percentage")
    @ColumnInfo(name = "score_percentage") val scorePercentage: Float
)
