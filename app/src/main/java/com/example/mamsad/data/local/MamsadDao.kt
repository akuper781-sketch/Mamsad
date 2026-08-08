package com.example.mamsad.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MamsadDao {
    @Query("SELECT * FROM kindergartens")
    fun getAllKindergartens(): Flow<List<KindergartenEntity>>

    @Query("SELECT * FROM kindergartens WHERE isFavorite = 1")
    fun getFavoriteKindergartens(): Flow<List<KindergartenEntity>>

    @Query("SELECT * FROM kindergartens WHERE id = :id")
    suspend fun getKindergartenById(id: Long): KindergartenEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKindergartens(list: List<KindergartenEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKindergarten(item: KindergartenEntity)

    @Update
    suspend fun updateKindergarten(item: KindergartenEntity)

    @Query("UPDATE kindergartens SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean)

    // Reviews
    @Query("SELECT * FROM reviews WHERE kindergartenId = :kindergartenId ORDER BY id DESC")
    fun getReviewsForKindergarten(kindergartenId: Long): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(list: List<ReviewEntity>)

    // Applications
    @Query("SELECT * FROM user_applications ORDER BY id DESC")
    fun getUserApplications(): Flow<List<UserApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(app: UserApplicationEntity)

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserProfile(profile: UserProfileEntity)
}
