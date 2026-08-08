package com.example.mamsad.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mamsad.data.model.Kindergarten
import com.example.mamsad.data.model.Review
import com.example.mamsad.data.model.UserApplication
import com.example.mamsad.data.model.UserProfile

@Entity(tableName = "kindergartens")
data class KindergartenEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val category: String,
    val city: String,
    val district: String,
    val address: String,
    val metro: String,
    val phone: String,
    val rating: Double,
    val reviewsCount: Int,
    val priceMonthly: Int,
    val ageGroup: String,
    val workingHours: String,
    val imageUrl: String,
    val description: String,
    val features: List<String>,
    val isFavorite: Boolean,
    val isVerified: Boolean,
    val websiteUrl: String
) {
    fun toDomain(): Kindergarten = Kindergarten(
        id = id,
        title = title,
        category = category,
        city = city,
        district = district,
        address = address,
        metro = metro,
        phone = phone,
        rating = rating,
        reviewsCount = reviewsCount,
        priceMonthly = priceMonthly,
        ageGroup = ageGroup,
        workingHours = workingHours,
        imageUrl = imageUrl,
        description = description,
        features = features,
        isFavorite = isFavorite,
        isVerified = isVerified,
        websiteUrl = websiteUrl
    )

    companion object {
        fun fromDomain(k: Kindergarten): KindergartenEntity = KindergartenEntity(
            id = k.id,
            title = k.title,
            category = k.category,
            city = k.city,
            district = k.district,
            address = k.address,
            metro = k.metro,
            phone = k.phone,
            rating = k.rating,
            reviewsCount = k.reviewsCount,
            priceMonthly = k.priceMonthly,
            ageGroup = k.ageGroup,
            workingHours = k.workingHours,
            imageUrl = k.imageUrl,
            description = k.description,
            features = k.features,
            isFavorite = k.isFavorite,
            isVerified = k.isVerified,
            websiteUrl = k.websiteUrl
        )
    }
}

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kindergartenId: Long,
    val userName: String,
    val userAvatar: String,
    val rating: Float,
    val date: String,
    val comment: String,
    val childAge: String
) {
    fun toDomain(): Review = Review(
        id = id,
        kindergartenId = kindergartenId,
        userName = userName,
        userAvatar = userAvatar,
        rating = rating,
        date = date,
        comment = comment,
        childAge = childAge
    )

    companion object {
        fun fromDomain(r: Review): ReviewEntity = ReviewEntity(
            id = r.id,
            kindergartenId = r.kindergartenId,
            userName = r.userName,
            userAvatar = r.userAvatar,
            rating = r.rating,
            date = r.date,
            comment = r.comment,
            childAge = r.childAge
        )
    }
}

@Entity(tableName = "user_applications")
data class UserApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kindergartenId: Long,
    val kindergartenTitle: String,
    val parentName: String,
    val phone: String,
    val childName: String,
    val childAge: String,
    val notes: String,
    val status: String,
    val createdDate: String
) {
    fun toDomain(): UserApplication = UserApplication(
        id = id,
        kindergartenId = kindergartenId,
        kindergartenTitle = kindergartenTitle,
        parentName = parentName,
        phone = phone,
        childName = childName,
        childAge = childAge,
        notes = notes,
        status = status,
        createdDate = createdDate
    )

    companion object {
        fun fromDomain(a: UserApplication): UserApplicationEntity = UserApplicationEntity(
            id = a.id,
            kindergartenId = a.kindergartenId,
            kindergartenTitle = a.kindergartenTitle,
            parentName = a.parentName,
            phone = a.phone,
            childName = a.childName,
            childAge = a.childAge,
            notes = a.notes,
            status = a.status,
            createdDate = a.createdDate
        )
    }
}

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val email: String,
    val phone: String,
    val city: String,
    val notificationsEnabled: Boolean
) {
    fun toDomain(): UserProfile = UserProfile(
        id = id,
        name = name,
        email = email,
        phone = phone,
        city = city,
        notificationsEnabled = notificationsEnabled
    )

    companion object {
        fun fromDomain(p: UserProfile): UserProfileEntity = UserProfileEntity(
            id = p.id,
            name = p.name,
            email = p.email,
            phone = p.phone,
            city = p.city,
            notificationsEnabled = p.notificationsEnabled
        )
    }
}
