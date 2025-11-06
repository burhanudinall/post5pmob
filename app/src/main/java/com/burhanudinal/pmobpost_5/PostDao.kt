package com.burhanudinal.pmobpost_5

import androidx.lifecycle.LiveData
import androidx.room.*


@Dao
interface PostDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post)

    @Update
    suspend fun updatePost(post: Post)

    @Insert
    suspend fun insertPosts(posts: List<Post>)

    @Query("SELECT COUNT(*) FROM posts_table")
    suspend fun getPostCount(): Int

    @Query("DELETE FROM posts_table")
    suspend fun deleteAllPosts()

    @Delete
    suspend fun deletePost(post: Post)

    @Query("SELECT * FROM posts_table ORDER BY id DESC")
    fun getAllPosts(): LiveData<List<Post>>
}