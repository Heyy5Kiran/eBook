package com.example.data.model

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    BN("bn", "বাংলা")
}

enum class JobCategory(val id: String, val titleEn: String, val titleBn: String) {
    GOVERNMENT("government", "Government", "সরকারি"),
    BANK("bank", "Bank", "ব্যাংক"),
    NGO("ngo", "NGO", "এনজিও"),
    PRIVATE("private", "Private", "বেসরকারি"),
    DEFENCE("defence", "Defence", "প্রতিরক্ষা"),
    EDUCATION("education", "Education", "শিক্ষা"),
    HEALTHCARE("healthcare", "Healthcare", "স্বাস্থ্যসেবা"),
    OTHER("other", "Other", "অন্যান্য");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) titleBn else titleEn

    companion object {
        fun fromId(id: String): JobCategory = entries.find { it.id.equals(id, ignoreCase = true) } ?: OTHER
    }
}

enum class BookCategory(val id: String, val titleEn: String, val titleBn: String) {
    GOVT_PREP("govt_prep", "Govt Job Prep", "সরকারি চাকরি প্রস্তুতি"),
    BANK_PREP("bank_prep", "Bank Job Prep", "ব্যাংক চাকরি প্রস্তুতি"),
    NGO_PREP("ngo_prep", "NGO Prep", "এনজিও প্রস্তুতি"),
    GK("gk", "General Knowledge", "সাধারণ জ্ঞান"),
    BANGLA("bangla", "Bangla", "বাংলা"),
    ENGLISH("english", "English", "ইংরেজি"),
    MATH("math", "Mathematics", "গণিত"),
    ICT("ict", "ICT", "আইসিটি"),
    SCIENCE("science", "Science", "বিজ্ঞান"),
    PREV_QUESTIONS("prev_questions", "Previous Questions", "বিগত প্রশ্ন"),
    MODEL_TESTS("model_tests", "Model Tests", "মডেল টেস্ট"),
    OTHER("other", "Other", "অন্যান্য");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) titleBn else titleEn

    companion object {
        fun fromId(id: String): BookCategory = entries.find { it.id.equals(id, ignoreCase = true) } ?: OTHER
    }
}

data class JobCircular(
    val id: String,
    val title: String,
    val titleBn: String,
    val organization: String,
    val category: JobCategory,
    val publishedDate: String,
    val deadline: String,
    val vacancies: String?,
    val salary: String?,
    val description: String,
    val qualifications: String,
    val applyInstructions: String,
    val officialUrl: String,
    val sourceReference: String,
    val circularCode: String,
    val isFeatured: Boolean = false,
    val isBookmarked: Boolean = false,
    val daysRemaining: Int = 14
)

data class PdfBook(
    val id: String,
    val title: String,
    val titleBn: String,
    val author: String,
    val category: BookCategory,
    val fileSizeLabel: String,
    val fileSizeBytes: Long,
    val pageCount: Int,
    val uploadDate: String,
    val description: String,
    val downloadAvailable: Boolean,
    val isPopular: Boolean = false,
    val coverStyle: String = "bcs",
    val localFileName: String? = null,
    val remoteSignedUrlPath: String? = null,
    val sha256Checksum: String? = null,
    val isDownloaded: Boolean = false,
    val lastReadPage: Int = 0
)

data class UserSession(
    val userId: String,
    val fullName: String,
    val email: String,
    val role: String,
    val isAuthenticated: Boolean,
    val isOfflineDemo: Boolean = false
)

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val category: String,
    val timestampLabel: String,
    val isRead: Boolean = false
)

data class NotificationPrefs(
    val governmentJobs: Boolean = true,
    val bankJobs: Boolean = true,
    val ngoJobs: Boolean = true,
    val newPdfs: Boolean = true,
    val deadlineReminders: Boolean = true,
    val announcements: Boolean = true
)

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED
}

data class DownloadRecord(
    val bookId: String,
    val title: String,
    val author: String,
    val categoryId: String,
    val localPath: String,
    val sizeBytes: Long,
    val sha256: String,
    val verifiedIntegrity: Boolean,
    val progress: Float,
    val status: DownloadStatus,
    val downloadedAt: Long
)
