package com.example.mamsad.data.repository

import com.example.mamsad.data.local.KindergartenEntity
import com.example.mamsad.data.local.MamsadDao
import com.example.mamsad.data.local.ReviewEntity
import com.example.mamsad.data.local.UserApplicationEntity
import com.example.mamsad.data.local.UserProfileEntity
import com.example.mamsad.data.model.Kindergarten
import com.example.mamsad.data.model.Review
import com.example.mamsad.data.model.UserApplication
import com.example.mamsad.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MamsadRepository(private val dao: MamsadDao) {

    val allKindergartens: Flow<List<Kindergarten>> = dao.getAllKindergartens()
        .map { entities -> entities.map { it.toDomain() } }

    val favoriteKindergartens: Flow<List<Kindergarten>> = dao.getFavoriteKindergartens()
        .map { entities -> entities.map { it.toDomain() } }

    val userApplications: Flow<List<UserApplication>> = dao.getUserApplications()
        .map { entities -> entities.map { it.toDomain() } }

    val userProfile: Flow<UserProfile> = dao.getUserProfile()
        .map { entity -> entity?.toDomain() ?: UserProfile() }

    fun getReviewsForKindergarten(id: Long): Flow<List<Review>> =
        dao.getReviewsForKindergarten(id).map { entities -> entities.map { it.toDomain() } }

    suspend fun toggleFavorite(id: Long, currentIsFavorite: Boolean) {
        dao.updateFavoriteStatus(id, !currentIsFavorite)
    }

    suspend fun addReview(review: Review) {
        dao.insertReview(ReviewEntity.fromDomain(review))
        // Also update reviewsCount and average rating in kindergarten entity
        val kEntity = dao.getKindergartenById(review.kindergartenId)
        if (kEntity != null) {
            val newCount = kEntity.reviewsCount + 1
            val newRating = ((kEntity.rating * kEntity.reviewsCount) + review.rating) / newCount
            val updated = kEntity.copy(
                reviewsCount = newCount,
                rating = String.format(Locale.US, "%.1f", newRating).toDoubleOrNull() ?: newRating
            )
            dao.updateKindergarten(updated)
        }
    }

    suspend fun submitApplication(app: UserApplication) {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale("ru"))
        val dateStr = dateFormat.format(Date())
        val appWithDate = app.copy(createdDate = dateStr)
        dao.insertApplication(UserApplicationEntity.fromDomain(appWithDate))
    }

    suspend fun updateUserProfile(profile: UserProfile) {
        dao.insertOrUpdateUserProfile(UserProfileEntity.fromDomain(profile))
    }

    suspend fun checkAndPrepopulateInitialData() {
        val initialUserProfile = UserProfileEntity(
            id = 1,
            name = "Екатерина Иванова",
            email = "e.ivanova@mamsad.ru",
            phone = "+7 (916) 555-01-92",
            city = "Москва",
            notificationsEnabled = true
        )
        dao.insertOrUpdateUserProfile(initialUserProfile)

        // Seed initial Kindergartens catalog from Mamsad.ru directory
        val initialList = listOf(
            Kindergarten(
                id = 101,
                title = "Частный детский сад «Солнечный город»",
                category = "Частный детский сад & Ясли",
                city = "Москва",
                district = "ЦАО",
                address = "ул. Арбат, д. 28, стр. 2",
                metro = "Арбатская (4 мин)",
                phone = "+7 (495) 789-32-10",
                rating = 4.9,
                reviewsCount = 34,
                priceMonthly = 55000,
                ageGroup = "от 1.5 до 7 лет",
                workingHours = "07:30 – 19:30",
                imageUrl = "https://images.unsplash.com/photo-1587654780291-39c9404d746b?w=800&q=80",
                description = "Современный билингвальный детский сад премиум-класса с профессиональными носителями английского языка, собственным закрытым двором, игровыми комплексами и сбалансированным 5-разовым органическим питанием.",
                features = listOf("Английский с носителем", "Видеонаблюдение 24/7", "Собственная кухня", "Логопед и Психолог", "Монтессори", "Соляная пещера", "Бассейн"),
                isFavorite = true,
                isVerified = true,
                websiteUrl = "https://mamsad.ru/sad/solnechny-gorod"
            ),
            Kindergarten(
                id = 102,
                title = "Детский сад и ясли «Smart Kids»",
                category = "Частный детский сад",
                city = "Москва",
                district = "ЗАО",
                address = "Кутузовский проспект, д. 45",
                metro = "Парк Победы (6 мин)",
                phone = "+7 (495) 432-10-98",
                rating = 4.8,
                reviewsCount = 29,
                priceMonthly = 48000,
                ageGroup = "от 1 года до 6 лет",
                workingHours = "08:00 – 20:00",
                imageUrl = "https://images.unsplash.com/photo-1502086223501-7ea6ecd79368?w=800&q=80",
                description = "Инновационный центр развития ребенка по системе STEM и Реджио Эмилия. Изучение программирования, робототехники, творческих мастерских и ментальной арифметики.",
                features = listOf("STEM образование", "Робототехника", "Видеонаблюдение 24/7", "Бассейн", "Хореография", "Подготовка к школе"),
                isFavorite = false,
                isVerified = true,
                websiteUrl = "https://mamsad.ru/sad/smart-kids"
            ),
            Kindergarten(
                id = 103,
                title = "Академия детства «Маленькие гении»",
                category = "Развивающий центр & Ясли",
                city = "Москва",
                district = "ЮАО",
                address = "Варшавское шоссе, д. 102",
                metro = "Чертановская (3 мин)",
                phone = "+7 (495) 234-56-78",
                rating = 4.7,
                reviewsCount = 42,
                priceMonthly = 38000,
                ageGroup = "от 1.5 до 7 лет",
                workingHours = "07:00 – 19:00",
                imageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=800&q=80",
                description = "Уютный детский сад с индивидуальным подходом к каждому ребенку. Небольшие группы до 10 человек, нейрогимнастика, музыка и живопись.",
                features = listOf("Группы до 10 детей", "Нейрогимнастика", "Соляная пещера", "Собственная кухня", "Музыкальная студия"),
                isFavorite = false,
                isVerified = true,
                websiteUrl = "https://mamsad.ru/sad/malenkie-genii"
            ),
            Kindergarten(
                id = 104,
                title = "Билингвальный сад «Kids Planet»",
                category = "Частный детский сад",
                city = "Москва",
                district = "САО",
                address = "Ленинградский проспект, д. 68",
                metro = "Сокол (5 мин)",
                phone = "+7 (495) 876-54-32",
                rating = 4.9,
                reviewsCount = 51,
                priceMonthly = 62000,
                ageGroup = "от 2 до 7 лет",
                workingHours = "08:00 – 19:00",
                imageUrl = "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=800&q=80",
                description = "Мандарин и Английский с первыми годами жизни. Погружение в языковую среду с носителем, дипломированные педагоги из Великобритании.",
                features = listOf("Английский с носителем", "Китайский язык", "Шахматный клуб", "Спортивный комплекс", "Охраняемая территория"),
                isFavorite = true,
                isVerified = true,
                websiteUrl = "https://mamsad.ru/sad/kids-planet"
            ),
            Kindergarten(
                id = 105,
                title = "Детский сад «Сказка и здоровье»",
                category = "Частный детский сад с бассейном",
                city = "Москва",
                district = "СЗАО",
                address = "ул. Маршала Жукова, д. 19",
                metro = "Полежаевская (8 мин)",
                phone = "+7 (495) 345-67-89",
                rating = 4.6,
                reviewsCount = 23,
                priceMonthly = 42000,
                ageGroup = "от 1 года до 7 лет",
                workingHours = "07:30 – 19:30",
                imageUrl = "https://images.unsplash.com/photo-1516627145497-ae6968895b74?w=800&q=80",
                description = "Оздоровительный детский сад с собственным крытым теплым бассейном, лечебной физкультурой, закаливанием и соляной пещерой.",
                features = listOf("Теплый бассейн", "Соляная пещера", "ЛФК и массаж", "Врач-педиатр", "Эко-питание"),
                isFavorite = false,
                isVerified = true,
                websiteUrl = "https://mamsad.ru/sad/skazka-zdorovie"
            ),
            Kindergarten(
                id = 106,
                title = "Монтессори центр «Радужное Детство»",
                category = "Монтессори детский сад",
                city = "Санкт-Петербург",
                district = "Приморский",
                address = "Коломяжский проспект, д. 15",
                metro = "Пионерская (5 мин)",
                phone = "+7 (812) 654-32-10",
                rating = 4.9,
                reviewsCount = 38,
                priceMonthly = 39000,
                ageGroup = "от 1.5 до 7 лет",
                workingHours = "08:00 – 19:00",
                imageUrl = "https://images.unsplash.com/photo-1588072432836-e10032774350?w=800&q=80",
                description = "Акредитованный Монтессори-центр AMI стандарта. Среда самостоятельного развития, развитие крупной и мелкой моторики, этикета и сенсорики.",
                features = listOf("Монтессори AMI", "Собственная кухня", "Песочная терапия", "Музыка Орфа", "Логопед"),
                isFavorite = false,
                isVerified = true,
                websiteUrl = "https://mamsad.ru/sad/raduzhnoe-detstvo"
            ),
            Kindergarten(
                id = 107,
                title = "Эко-садик «Лесная Сказка»",
                category = "Частный детский сад",
                city = "Казань",
                district = "Вахитовский",
                address = "ул. Баумана, д. 42",
                metro = "Площадь Тукая (3 мин)",
                phone = "+7 (843) 210-98-76",
                rating = 4.8,
                reviewsCount = 19,
                priceMonthly = 32000,
                ageGroup = "от 2 до 6 лет",
                workingHours = "07:30 – 18:30",
                imageUrl = "https://images.unsplash.com/photo-1576495199011-eb94736d05d6?w=800&q=80",
                description = "Экологический детский сад с натуральной деревянной мебелью, фитобаром, прогулками в парке и изучением живой природы.",
                features = listOf("Эко-питание", "Деревянные игрушки", "Занятия на свежем воздухе", "Татарский и Английский языки"),
                isFavorite = false,
                isVerified = true,
                websiteUrl = "https://mamsad.ru/sad/lesnaya-skazka"
            )
        )

        dao.insertKindergartens(initialList.map { KindergartenEntity.fromDomain(it) })

        // Initial Reviews
        val initialReviews = listOf(
            Review(
                kindergartenId = 101,
                userName = "Мария Смирнова",
                userAvatar = "",
                rating = 5.0f,
                date = "12.07.2026",
                comment = "Замечательный садик! Ходим в «Солнечный город» уже второй год. Дочка в восторге от воспитателей и английского языка. Отдельная благодарность поварам за домашние обеды!",
                childAge = "Дочь 4 года"
            ),
            Review(
                kindergartenId = 101,
                userName = "Алексей Петров",
                userAvatar = "",
                rating = 4.8f,
                date = "28.06.2026",
                comment = "Очень чистые просторные группы, современная онлайн видеокамера для родителей. Нам идеально подходит по району в ЦАО.",
                childAge = "Сын 3 года"
            ),
            Review(
                kindergartenId = 102,
                userName = "Ольга Васильева",
                userAvatar = "",
                rating = 5.0f,
                date = "04.08.2026",
                comment = "Smart Kids поразил нас занятием по робототехнике. Ребенок каждый день идет туда с радостью!",
                childAge = "Сын 5 лет"
            )
        )
        dao.insertReviews(initialReviews.map { ReviewEntity.fromDomain(it) })

        // Initial sample application
        val initialApp = UserApplication(
            kindergartenId = 101,
            kindergartenTitle = "Частный детский сад «Солнечный город»",
            parentName = "Екатерина Иванова",
            phone = "+7 (916) 555-01-92",
            childName = "София",
            childAge = "3 года",
            notes = "Хотим записаться на экскурсию во вторник в 10:00",
            status = "Приглашение на экскурсию",
            createdDate = "05.08.2026, 14:30"
        )
        dao.insertApplication(UserApplicationEntity.fromDomain(initialApp))
    }
}
