package com.example.gradetrack.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "students")
@Serializable
data class Student(
    @PrimaryKey(autoGenerate = true)
    @SerialName("student_id")
    @ColumnInfo(name = "student_id") val studentId: Int = 0,
    @SerialName("name")
    val name: String,
    @SerialName("email")
    val email: String,
    @SerialName("password")
    val password: String,
    @SerialName("program")
    val program: String,
    @SerialName("matric_no")
    @ColumnInfo(name = "matric_no") val matricNo: String
)
