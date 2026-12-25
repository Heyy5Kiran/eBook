package com.example.data.seed

import com.example.data.local.BookEntity
import com.example.data.local.JobEntity
import com.example.data.local.NotificationEntity

object SeedData {

    val initialJobs = listOf(
        JobEntity(
            id = "job-bpsc-47",
            title = "47th BCS Preliminary & Cadre Circular",
            titleBn = "৪৭তম বিসিএস প্রিলিমিনারি ও ক্যাডার নিয়োগ বিজ্ঞপ্তি",
            organization = "Bangladesh Public Service Commission (BPSC)",
            categoryId = "government",
            publishedDate = "2026-12-18",
            deadline = "2027-01-31",
            vacancies = "3,487 Posts",
            salary = "BDT 22,000 – 53,060 (Grade 9)",
            description = "Combined competitive examination for recruitment into General, Technical/Professional, and Education cadres across ministries of the Government of Bangladesh.",
            qualifications = "Honours degree or equivalent in any recognized university discipline. Minimum CGPA per cadre criteria. Age limit 21 to 32 years.",
            applyInstructions = "Complete Form-1 online at bpsc.teletalk.com.bd, upload 300x300 photo and 300x80 signature, then pay application fee via Teletalk SMS within 72 hours.",
            officialUrl = "https://bpsc.gov.bd/",
            sourceReference = "bdgovtjob.net (Official BPSC Gazette)",
            circularCode = "BPSC-47-2026",
            isFeatured = true,
            daysRemaining = 37
        ),
        JobEntity(
            id = "job-bb-ad",
            title = "Assistant Director (General) — Bangladesh Bank",
            titleBn = "সহকারী পরিচালক (জেনারেল) — বাংলাদেশ ব্যাংক",
            organization = "Bangladesh Bank",
            categoryId = "bank",
            publishedDate = "2026-12-20",
            deadline = "2027-01-18",
            vacancies = "225 Posts",
            salary = "BDT 22,000 – 53,060 + Central Bank Allowances",
            description = "Central bank officer recruitment covering monetary policy analysis, banking regulation, foreign exchange supervision, and financial stability operations.",
            qualifications = "4-year Honours or Master's degree in any subject with at least two first divisions/classes and no third division.",
            applyInstructions = "Apply exclusively through erecruitment.bb.org.bd. Preserve your CV Identification Number and Tracking Page for admit card download.",
            officialUrl = "https://erecruitment.bb.org.bd/",
            sourceReference = "bdgovt.info (BB Official Career)",
            circularCode = "BB-AD-2026-14",
            isFeatured = true,
            daysRemaining = 24
        ),
        JobEntity(
            id = "job-sonali-so",
            title = "Combined 8 Banks — Senior Officer (General)",
            titleBn = "সমন্বিত ৮ ব্যাংক — সিনিয়র অফিসার (জেনারেল)",
            organization = "Bankers' Selection Committee Secretariat",
            categoryId = "bank",
            publishedDate = "2026-12-15",
            deadline = "2027-01-10",
            vacancies = "974 Posts",
            salary = "BDT 22,000 – 53,060 (Grade 9)",
            description = "Combined recruitment for Sonali, Janata, Agrani, Rupali, BDBL, Krishi Bank, RAKUB, and Ansar-VDP Unnayan Bank across Bangladesh.",
            qualifications = "4-year Honours or Master's degree from a recognized university with minimum required division/GPA criteria.",
            applyInstructions = "Submit online application via erecruitment.bb.org.bd and confirm job ID fee through Rocket mobile banking before deadline.",
            officialUrl = "https://erecruitment.bb.org.bd/",
            sourceReference = "bdgovtjob.net (BSCS Notice)",
            circularCode = "BSCS-2026-102",
            isFeatured = false,
            daysRemaining = 16
        ),
        JobEntity(
            id = "job-brac-pm",
            title = "Project Manager — Climate Resilience & Livelihoods",
            titleBn = "প্রজেক্ট ম্যানেজার — জলবায়ু সহনশীলতা ও জীবিকা",
            organization = "BRAC Bangladesh",
            categoryId = "ngo",
            publishedDate = "2026-12-21",
            deadline = "2027-01-05",
            vacancies = "12 Posts",
            salary = "Negotiable + Festival Bonus & Health Cover",
            description = "Lead field-level adaptation programs across Khulna, Barishal, and coastal districts in partnership with local union parishads and donor agencies.",
            qualifications = "Master's in Development Studies, Economics, Environmental Science, or related field with 3+ years NGO program management experience.",
            applyInstructions = "Apply online through BRAC Careers Portal with updated CV and brief cover note highlighting field leadership results.",
            officialUrl = "https://careers.brac.net/",
            sourceReference = "BRAC Official Careers",
            circularCode = "BRAC-CRL-88",
            isFeatured = true,
            daysRemaining = 11
        ),
        JobEntity(
            id = "job-dpe-at",
            title = "Government Primary Assistant Teacher Recruitment",
            titleBn = "সরকারি প্রাথমিক বিদ্যালয় সহকারী শিক্ষক নিয়োগ",
            organization = "Directorate of Primary Education (DPE)",
            categoryId = "education",
            publishedDate = "2026-12-12",
            deadline = "2027-01-12",
            vacancies = "6,531 Posts",
            salary = "BDT 11,000 – 26,590 (Grade 13)",
            description = "Recruitment of Assistant Teachers for government primary schools in Dhaka, Chattogram, Rajshahi, Sylhet, and Rangpur divisions.",
            qualifications = "Bachelor's degree with minimum 2nd class/CGPA equivalent from any recognized university.",
            applyInstructions = "Fill the form at dpe.teletalk.com.bd and confirm payment via Teletalk prepaid SMS using User ID.",
            officialUrl = "https://www.dpe.gov.bd/",
            sourceReference = "bdgovtjob.net (DPE Notice)",
            circularCode = "DPE-AT-2026",
            isFeatured = false,
            daysRemaining = 18
        ),
        JobEntity(
            id = "job-army-bma",
            title = "Bangladesh Army — 95th BMA Long Course Officer",
            titleBn = "বাংলাদেশ সেনাবাহিনী — ৯৫তম বিএমএ দীর্ঘমেয়াদি কোর্স",
            organization = "Bangladesh Army",
            categoryId = "defence",
            publishedDate = "2026-12-14",
            deadline = "2027-01-25",
            vacancies = "Multiple Commissioned Posts",
            salary = "As per Armed Forces Pay Scale",
            description = "Commissioned Officer training program at Bangladesh Military Academy, Bhatiary, Chattogram for eligible unmarried Bangladeshi citizens.",
            qualifications = "HSC & SSC with GPA 5.00 in one and minimum 4.50 in the other (or A/O-level equivalent). Height and medical standards apply.",
            applyInstructions = "Register online at joinbangladesharmy.army.mil.bd, download preliminary exam call-up letter, and attend regional selection center.",
            officialUrl = "https://joinbangladesharmy.army.mil.bd/",
            sourceReference = "bdgovt.info (ISPR Release)",
            circularCode = "ARMY-BMA-95",
            isFeatured = false,
            daysRemaining = 31
        ),
        JobEntity(
            id = "job-dghs-nurse",
            title = "Senior Staff Nurse — Directorate General of Health",
            titleBn = "সিনিয়র স্টাফ নার্স — স্বাস্থ্য অধিদপ্তর",
            organization = "Ministry of Health & Family Welfare",
            categoryId = "healthcare",
            publishedDate = "2026-12-19",
            deadline = "2027-01-09",
            vacancies = "1,240 Posts",
            salary = "BDT 16,000 – 38,640 (Grade 10)",
            description = "Deployment to Upazila Health Complexes, District Sadar Hospitals, and tertiary medical college hospitals nationwide.",
            qualifications = "Diploma in Nursing Science & Midwifery or BSc in Nursing with valid BNMC registration certificate.",
            applyInstructions = "Submit online application through bpsc.teletalk.com.bd under Non-Cadre Nursing category.",
            officialUrl = "https://dghs.gov.bd/",
            sourceReference = "bdgovtjob.net (DGHS Circular)",
            circularCode = "DGHS-SSN-40",
            isFeatured = false,
            daysRemaining = 15
        ),
        JobEntity(
            id = "job-grameen-eng",
            title = "Backend Software Engineer (Kotlin / Python)",
            titleBn = "ব্যাকএন্ড সফটওয়্যার ইঞ্জিনিয়ার (কটলিন / পাইথন)",
            organization = "Dhaka FinTech Solutions Ltd.",
            categoryId = "private",
            publishedDate = "2026-12-22",
            deadline = "2027-01-07",
            vacancies = "4 Posts",
            salary = "BDT 85,000 – 130,000 / month",
            description = "Build resilient REST APIs, PostgreSQL data models, and cloud-native payment notification workflows for mobile financial services.",
            qualifications = "BSc in CSE/SWE or equivalent experience with Python FastAPI, PostgreSQL, Docker, and automated testing.",
            applyInstructions = "Send resume, GitHub portfolio link, and brief engineering note via the official careers page.",
            officialUrl = "https://chakrirbazar.example/careers",
            sourceReference = "Verified Private Employer",
            circularCode = "DFSL-ENG-12",
            isFeatured = false,
            daysRemaining = 13
        ),
        JobEntity(
            id = "job-breb-ae",
            title = "Assistant Engineer (Electrical / IT) — BREB",
            titleBn = "সহকারী প্রকৌশলী (ইলেকট্রিক্যাল / আইটি) — আরইবি",
            organization = "Bangladesh Rural Electrification Board",
            categoryId = "other",
            publishedDate = "2026-12-16",
            deadline = "2027-01-14",
            vacancies = "68 Posts",
            salary = "BDT 22,000 – 53,060 (Grade 9)",
            description = "Supervise smart grid maintenance, substation telemetry, and rural distribution automation projects.",
            qualifications = "BSc in Electrical & Electronic Engineering or Computer Science & Engineering from a recognized university.",
            applyInstructions = "Apply online at breb.teletalk.com.bd and upload scanned degree certificate before closing date.",
            officialUrl = "https://www.reb.gov.bd/",
            sourceReference = "bdgovt.info (BREB Notice)",
            circularCode = "BREB-AE-2026",
            isFeatured = false,
            daysRemaining = 20
        )
    )

    val initialBooks = listOf(
        BookEntity(
            id = "book-bcs-master",
            title = "BCS Preliminary Master Digest",
            titleBn = "বিসিএস প্রিলিমিনারি মাস্টার ডাইজেস্ট",
            author = "Chakrir Bazar Editorial",
            categoryId = "govt_prep",
            fileSizeLabel = "142 KB • Study Edition",
            fileSizeBytes = 145000L,
            pageCount = 5,
            uploadDate = "2026-12-20",
            description = "High-yield preliminary preparation covering Bangladesh Affairs, Constitution, International Relations, and exam strategy.",
            downloadAvailable = true,
            isPopular = true,
            coverStyle = "bcs",
            localFileName = "bcs_prelim_master_digest.pdf",
            sha256Checksum = null
        ),
        BookEntity(
            id = "book-bank-prep",
            title = "Bangladesh Bank & Combined Bank Guide",
            titleBn = "বাংলাদেশ ব্যাংক ও সমন্বিত ব্যাংক গাইড",
            author = "Dr. Tanvir Ahmed",
            categoryId = "bank_prep",
            fileSizeLabel = "128 KB • Study Edition",
            fileSizeBytes = 131000L,
            pageCount = 5,
            uploadDate = "2026-12-19",
            description = "Targeted guide for AD and Senior Officer exams: quantitative aptitude, banking terminology, analytical puzzles, and focus writing.",
            downloadAvailable = true,
            isPopular = true,
            coverStyle = "bank",
            localFileName = "bank_job_complete_guide.pdf",
            sha256Checksum = null
        ),
        BookEntity(
            id = "book-bangla-notes",
            title = "Bangla Grammar & Literature Capsule",
            titleBn = "বাংলা ব্যাকরণ ও সাহিত্য ক্যাপসুল",
            author = "Farhana Rahman",
            categoryId = "bangla",
            fileSizeLabel = "116 KB • Study Edition",
            fileSizeBytes = 119000L,
            pageCount = 4,
            uploadDate = "2026-12-18",
            description = "Essential summary of Sandhi, Samas, Karok, Shuddhikaran, and milestone works from Ancient to Modern Bangla literature.",
            downloadAvailable = true,
            isPopular = true,
            coverStyle = "bcs",
            localFileName = "bangla_grammar_capsule.pdf",
            sha256Checksum = null
        ),
        BookEntity(
            id = "book-english-prep",
            title = "Competitive English Vocabulary & Grammar",
            titleBn = "প্রতিযোগিতামূলক ইংরেজি ব্যাকরণ ও ভোকাবুলারি",
            author = "Md. Mahmudul Hasan",
            categoryId = "english",
            fileSizeLabel = "122 KB • Study Edition",
            fileSizeBytes = 125000L,
            pageCount = 4,
            uploadDate = "2026-12-17",
            description = "High-frequency synonyms, prepositions, right forms of verbs, idioms, and sentence correction rules for job tests.",
            downloadAvailable = true,
            isPopular = false,
            coverStyle = "bank",
            localFileName = "competitive_english_guide.pdf",
            sha256Checksum = null
        ),
        BookEntity(
            id = "book-math-shortcuts",
            title = "Quantitative Math & Mental Ability Handbook",
            titleBn = "গণিত ও মানসিক দক্ষতা হ্যান্ডবুক",
            author = "Arifur Islam",
            categoryId = "math",
            fileSizeLabel = "118 KB • Study Edition",
            fileSizeBytes = 121000L,
            pageCount = 4,
            uploadDate = "2026-12-15",
            description = "Quick formulas for percentages, ratio-proportion, profit & loss, interest, permutations, and geometric reasoning.",
            downloadAvailable = true,
            isPopular = false,
            coverStyle = "bcs",
            localFileName = "quantitative_math_handbook.pdf",
            sha256Checksum = null
        ),
        BookEntity(
            id = "book-ict-science",
            title = "ICT, Computer & Everyday Science Notes",
            titleBn = "আইসিটি, কম্পিউটার ও দৈনন্দিন বিজ্ঞান নোটস",
            author = "Nusrat Jahan",
            categoryId = "ict",
            fileSizeLabel = "110 KB • Study Edition",
            fileSizeBytes = 112000L,
            pageCount = 4,
            uploadDate = "2026-12-14",
            description = "Networking fundamentals, databases, cybersecurity basics, cloud concepts, and high-frequency physics/biology facts.",
            downloadAvailable = true,
            isPopular = false,
            coverStyle = "bank",
            localFileName = "ict_everyday_science_notes.pdf",
            sha256Checksum = null
        ),
        BookEntity(
            id = "book-ngo-prep",
            title = "NGO Development Sector Interview Prep",
            titleBn = "এনজিও ডেভেলপমেন্ট সেক্টর ইন্টারভিউ প্রস্তুতি",
            author = "Career Desk BD",
            categoryId = "ngo_prep",
            fileSizeLabel = "98 KB • Study Edition",
            fileSizeBytes = 100000L,
            pageCount = 4,
            uploadDate = "2026-12-12",
            description = "Logframe design, M&E indicators, proposal writing, safeguarding principles, and BRAC/UN interview questions.",
            downloadAvailable = true,
            isPopular = false,
            coverStyle = "bcs",
            localFileName = "ngo_interview_prep.pdf",
            sha256Checksum = null
        ),
        BookEntity(
            id = "book-gk-model",
            title = "Bangladesh GK & Recent Model Tests",
            titleBn = "বাংলাদেশ সাধারণ জ্ঞান ও মডেল টেস্ট",
            author = "Chakrir Bazar Editorial",
            categoryId = "model_tests",
            fileSizeLabel = "120 KB • Study Edition",
            fileSizeBytes = 123000L,
            pageCount = 4,
            uploadDate = "2026-12-10",
            description = "Compact model MCQ sets with verified answer keys for fast self-assessment across government and bank exams.",
            downloadAvailable = true,
            isPopular = true,
            coverStyle = "bank",
            localFileName = "bd_gk_model_tests.pdf",
            sha256Checksum = null
        )
    )

    val initialNotifications = listOf(
        NotificationEntity(
            id = "notif-1",
            title = "47th BCS Circular Published",
            body = "3,487 cadre posts open for application. Deadline: 31 January 2027.",
            category = "Government",
            timestampLabel = "Today • 10:15 AM"
        ),
        NotificationEntity(
            id = "notif-2",
            title = "Bangladesh Bank AD Recruitment",
            body = "225 Assistant Director (General) vacancies announced via erecruitment.bb.org.bd.",
            category = "Bank",
            timestampLabel = "Yesterday • 4:30 PM"
        ),
        NotificationEntity(
            id = "notif-3",
            title = "New Study PDFs Available",
            body = "BCS Preliminary Master Digest and Combined Bank Guide are ready for offline reading.",
            category = "PDF Library",
            timestampLabel = "2 days ago"
        ),
        NotificationEntity(
            id = "notif-4",
            title = "Deadline Reminder: BRAC Project Manager",
            body = "11 days remaining to submit your application for Climate Resilience roles.",
            category = "Deadline",
            timestampLabel = "3 days ago"
        )
    )

    fun chaptersForBook(bookId: String): List<Pair<String, List<String>>> = when (bookId) {
        "book-bcs-master" -> listOf(
            "Bangladesh Constitution Essentials" to listOf(
                "Adopted on 4 November 1972 and effective from 16 December 1972 with 11 Parts, 153 Articles, and 7 Schedules.",
                "Fundamental Rights are protected under Part III (Articles 26–47A); Article 27 guarantees equality before law.",
                "Article 44 grants citizens the right to move the High Court Division for enforcement of fundamental rights.",
                "Parliamentary system re-established through the 12th Constitutional Amendment in 1991."
            ),
            "Liberation War & National Heritage" to listOf(
                "Historic 7 March 1971 speech delivered at Race Course Maidan (now Suhrawardy Udyan), recognized by UNESCO.",
                "Proclamation of Independence issued from Mujibnagar on 10 April 1971; government sworn in on 17 April 1971.",
                "Bangladesh was divided into 11 sectors and 3 brigade forces (K, S, and Z Force) during the Liberation War.",
                "Final victory achieved on 16 December 1971."
            ),
            "Geography & Economy Snapshot" to listOf(
                "Total area is 147,570 sq km (revised official marine boundary added 118,813 sq km of maritime territory).",
                "Major rivers: Padma, Jamuna, Meghna, Brahmaputra, Teesta, Karnaphuli, and Surma.",
                "RMG exports, remittances, agriculture, and digital services remain the core pillars of GDP growth.",
                "Memorize recent national budget highlights, GDP targets, and mega-infrastructure milestones."
            ),
            "High-Yield Exam Strategy" to listOf(
                "Allocate 2 minutes per 5 MCQ questions in Bangla/GK to preserve time for Mathematics and Mental Ability.",
                "Never guess blindly when negative marking is 0.50 per wrong answer; eliminate two options first.",
                "Revise the last 10 years of BPSC previous questions to spot recurring themes and phrasing patterns.",
                "Practice full 200-mark OMR timed mock tests at least twice weekly during the final month."
            )
        )
        "book-bank-prep" -> listOf(
            "Central Bank & Monetary Policy" to listOf(
                "Bangladesh Bank regulates scheduled banks, manages foreign exchange reserves, and issues currency notes.",
                "Key policy tools: Repo Rate, Reverse Repo Rate, Bank Rate, CRR (Cash Reserve Ratio), and SLR.",
                "Inflation control balances money supply growth against sustainable credit flow to productive sectors.",
                "Understand MFS interoperability, RTGS, BEFTN, and NPSB clearing systems."
            ),
            "Quantitative Aptitude Shortcuts" to listOf(
                "Compound Interest: A = P(1 + r/100)^n. For 2 years, CI - SI = P(r/100)^2.",
                "Mixture & Alligation: Use weighted ratio cross-method to cut calculation time below 30 seconds.",
                "Work & Time: Convert individual days to LCM total work units to avoid fraction errors.",
                "Boat & Stream: Downstream = u + v; Upstream = u - v; Still water speed = (D + U) / 2."
            ),
            "Focus Writing Framework" to listOf(
                "Start with a crisp thesis paragraph defining the issue with one verified macroeconomic indicator.",
                "Structure body sections with 3 clear headings: Drivers, Challenges, and Policy Recommendations.",
                "Maintain formal, concise tone; avoid repetitive adjectives or unsupported claims.",
                "Reserve 5 minutes at the end to proofread grammar, figures, and transition flow."
            ),
            "Viva & Banking Ethics" to listOf(
                "Know the core mandate, recent initiatives, and annual report highlights of your target bank.",
                "Be ready to explain AML/CFT compliance, Basel III capital adequacy, and financial inclusion.",
                "Answer behavioral questions using the STAR method (Situation, Task, Action, Result).",
                "Demonstrate calm composure, honesty when uncertain, and customer-first mindset."
            )
        )
        else -> listOf(
            "Core Syllabus Overview" to listOf(
                "Identify high-weight chapters from the latest Bangladesh recruitment exam blueprints.",
                "Build a structured 6-week revision timetable balancing theory, short notes, and practice MCQs.",
                "Review weak areas daily using spaced repetition rather than passive rereading.",
                "Track accuracy percentages separately for each subject category."
            ),
            "Essential Key Concepts" to listOf(
                "Focus on rules that trigger frequent exam traps: exceptions, prepositions, ratios, and dates.",
                "Write one-line summary flashcards for definitions, formulas, and statutory terms.",
                "Group related facts into comparison tables to speed up rapid recall under exam pressure.",
                "Validate every practice question solution rather than memorizing only the letter option."
            ),
            "Practice Quick-Check Set" to listOf(
                "Attempt 20 timed questions in 15 minutes before checking the answer explanations.",
                "Mark uncertain items with a star so you can re-verify the underlying rule immediately.",
                "Record common silly mistakes in an error log reviewed every Friday evening.",
                "Stay consistent with calm breathing and clear prioritization during final exams."
            )
        )
    }
}
