package com.burhanudinal.pmobpost_5

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "posts_table")
data class Post(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    var username: String,
    var profileImageUrl: String,
    var postImageUrl: String?,
    var caption: String
) : Parcelable