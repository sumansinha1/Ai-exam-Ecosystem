package com.example.data

import android.content.Context
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

data class Question(
    val id: String,
    val textEn: String,
    val textBn: String,
    val optionsEn: List<String>,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationBn: String,
    val shortcutEn: String,
    val shortcutBn: String,
    val subject: String,
    val topic: String,
    val importance: Int, // 1 to 5
    val year: String,
    val difficulty: String = "Medium"
)

class AppRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    val bookmarkDao = db.bookmarkDao()
    val mistakeDao = db.mistakeDao()
    val mockTestResultDao = db.mockTestResultDao()
    val pdfDao = db.pdfDao()
    val studyPlanDao = db.studyPlanDao()

    // --- Static Core Questions Database ---
    val staticQuestions = mutableListOf(
        Question(
            id = "q1",
            textEn = "If the price of sugar is increased by 25%, by how much percent must a householder reduce the consumption of sugar so as not to increase the expenditure?",
            textBn = "যদি চিনির মূল্য ২৫% বৃদ্ধি পায়, তবে চিনির খরচ অপরিবর্তিত রাখতে গৃহকর্ত্রীকে চিনির ব্যবহার শতকরা কত কমাতে হবে?",
            optionsEn = listOf("20%", "25%", "15%", "33.33%"),
            optionsBn = listOf("২০%", "২৫%", "১৫%", "৩৩.৩৩%"),
            correctIndex = 0,
            explanationEn = "Formula: (r / (100 + r)) * 100 %. Given r = 25%. So, (25 / 125) * 100 = 20%. Therefore, consumption must be reduced by 20%.",
            explanationBn = "সূত্র: (r / (১০০ + r)) * ১০০ %। এখানে r = ২৫%। অতএব, (২৫ / ১২৫) * ১০০ = ২০%। সুতরাং ব্যবহার ২০% কমাতে হবে।",
            shortcutEn = "Shortcut: 25% increase means consumption becomes 100/125 = 4/5. Reduction is 1/5, which is 20%.",
            shortcutBn = "শর্টকাট: ২৫% বৃদ্ধি মানে নতুন খরচ ১২৫ টাকা হলে ২৫ টাকা কমাতে হবে। অতএব, ২৫/১২৫ = ১/৫ অংশ, যা হলো ২০%।",
            subject = "Mathematics",
            topic = "Percentage",
            importance = 5,
            year = "SSC CGL 2023"
        ),
        Question(
            id = "q2",
            textEn = "Which of the following Indus Valley Civilization sites is known for having a dockyard?",
            textBn = "সিন্ধু সভ্যতা অঞ্চলের কোন স্থানটি বন্দর বা ডকইয়ার্ড হিসাবে পরিচিত ছিল?",
            optionsEn = listOf("Harappa", "Mohenjo-daro", "Lothal", "Kalibangan"),
            optionsBn = listOf("হড়প্পা", "মহেঞ্জোদারো", "লোথাল", "কালিবঙ্গান"),
            correctIndex = 2,
            explanationEn = "Lothal in Gujarat had a massive dockyard connected to an old course of the Sabarmati river, proving maritime trade.",
            explanationBn = "গুজরাটের লোথাল অঞ্চলে সবরমতী নদীর প্রাচীন ধারার সাথে সংযুক্ত একটি বিশাল বন্দর বা ডকইয়ার্ড ছিল, যা তৎকালীন সামুদ্রিক বাণিজ্যের প্রমাণ দেয়।",
            shortcutEn = "Anchor Site: Lothal is the only major harbor of Harappan times (Water/Port = Lothal).",
            shortcutBn = "মনে রাখার টিপস: হরপ্পা যুগের একমাত্র প্রধান বন্দর ছিল লোথাল (জল/বন্দর = লোথাল)।",
            subject = "History",
            topic = "Indus Valley",
            importance = 4,
            year = "WBCS 2022"
        ),
        Question(
            id = "q3",
            textEn = "Two vessels contain milk and water in the ratio 3:2 and 4:1. If they are mixed in equal quantities, what is the new ratio of milk and water?",
            textBn = "দুটি পাত্রে দুধ ও জলের অনুপাত যথাক্রমে ৩:২ এবং ৪:১। যদি তাদের সমপরিমাণে মিশ্রিত করা হয়, তবে নতুন মিশ্রণে দুধ ও জলের অনুপাত কত হবে?",
            optionsEn = listOf("7:3", "3:1", "11:9", "5:2"),
            optionsBn = listOf("৭:৩", "৩:১", "১১:৯", "৫:২"),
            correctIndex = 0,
            explanationEn = "Vessel 1: Milk = 3/5, Water = 2/5. Vessel 2: Milk = 4/5, Water = 1/5. Adding them: Milk = (3/5 + 4/5) = 7/5. Water = (2/5 + 1/5) = 3/5. Ratio = 7:3.",
            explanationBn = "১ম পাত্র: দুধ = ৩/৫, জল = ২/৫। ২য় পাত্র: দুধ = ৪/৫, জল = ১/৫। যোগ করলে: দুধ = ৩/৫ + ৪/৫ = ৭/৫, জল = ২/৫ + ১/৫ = ৩/৫। অনুপাত = ৭:৩।",
            shortcutEn = "Shortcut: Since denominations are both 5 (3+2=5 and 4+1=5), directly sum milk (3+4=7) and water (2+1=3). New ratio is 7:3.",
            shortcutBn = "শর্টকাট: যেহেতু উভয় পাত্রের মোট অনুপাত সমপরিমাণ ৫ (৩+২=৫ এবং ৪+১=৫), তাই সরাসরি দুধের অনুপাত যোগ করুন (৩+৪=৭) এবং জলের অনুপাত যোগ করুন (২+১=৩)। নতুন অনুপাত ৭:৩।",
            subject = "Mathematics",
            topic = "Ratio & Proportion",
            importance = 4,
            year = "Railway NTPC 2021"
        ),
        Question(
            id = "q4",
            textEn = "Which layer of the atmosphere contains the ozone layer that protects us from harmful ultraviolet rays?",
            textBn = "বায়ুমণ্ডলের কোন স্তরে ওজোন স্তর রয়েছে যা আমাদের ক্ষতিকারক অতিবেগুনী রশ্মি থেকে রক্ষা করে?",
            optionsEn = listOf("Troposphere", "Stratosphere", "Mesosphere", "Thermosphere"),
            optionsBn = listOf("ট্রপোস্ফিয়ার", "স্ট্র্যাটোস্ফিয়ার", "মেসোস্ফিয়ার", "থার্মোস্ফিয়ার"),
            correctIndex = 1,
            explanationEn = "The ozone layer is located in the Stratosphere, approximately 15 to 35 km above the Earth's surface.",
            explanationBn = "ওজোন স্তরটি বায়ুমণ্ডলের স্ট্র্যাটোস্ফিয়ারে (Stratosphere) অবস্থিত, ভূপৃষ্ঠ থেকে প্রায় ১৫ থেকে ৩৫ কিমি উপরে।",
            shortcutEn = "Prefix Strat = Shelter of Ozone.",
            shortcutBn = "মনে রাখার কৌশল: স্ট্র্যাটোস্ফিয়ার (Stratosphere) = ওজোন স্তর (S এবং O যুক্ত)।",
            subject = "Geography",
            topic = "Atmosphere",
            importance = 5,
            year = "SSC CHSL 2023"
        ),
        Question(
            id = "q5",
            textEn = "A developer sells a software program for $120, making a profit of 20%. What was the cost price of the software?",
            textBn = "একজন ডেভেলপার ১২০ টাকায় একটি সফটওয়্যার বিক্রি করে ২০% লাভ করেন। সফটওয়্যারটির উৎপাদন খরচ বা ক্রয়মূল্য কত ছিল?",
            optionsEn = listOf("$100", "$96", "$105", "$110"),
            optionsBn = listOf("১০০ টাকা", "৯৬ টাকা", "১০৫ টাকা", "১১০ টাকা"),
            correctIndex = 0,
            explanationEn = "Cost Price = Selling Price / (1 + Profit%). Cost Price = $120 / 1.20 = $100.",
            explanationBn = "ক্রয়মূল্য = বিক্রয়মূল্য / (১ + লাভ)। ক্রয়মূল্য = ১২০ / ১.২০ = ১০০ টাকা।",
            shortcutEn = "Shortcut: 20% profit means SP is 120% of CP. So CP must be 100.",
            shortcutBn = "শর্টকাট: ২০% লাভ মানে বিক্রয়মূল্য ক্রয়মূল্যের ১২০%। যেহেতু ১২০ টাকার কথাই বলা হয়েছে, ক্রয়মূল্য সরাসরি ১০০ টাকা।",
            subject = "Mathematics",
            topic = "Profit & Loss",
            importance = 4,
            year = "SBI Clerk 2022"
        ),
        Question(
            id = "q6",
            textEn = "Who was the founder of the Maurya Empire?",
            textBn = "মৌর্য সাম্রাজ্যের প্রতিষ্ঠাতা কে ছিলেন?",
            optionsEn = listOf("Chandragupta Maurya", "Ashoka", "Bindusara", "Harsha"),
            optionsBn = listOf("চন্দ্রগুপ্ত মৌর্য", "অশোক", "বিন্দুসার", "হর্ষবর্ধন"),
            correctIndex = 0,
            explanationEn = "Chandragupta Maurya founded the Maurya Empire in 322 BCE after defeating the Nanda Dynasty with the help of Chanakya.",
            explanationBn = "চন্দ্রগুপ্ত মৌর্য চাণক্যের সহায়তায় নন্দ বংশকে পরাজিত করে ৩২২ খ্রিস্টপূর্বাব্দে মৌর্য সাম্রাজ্য প্রতিষ্ঠা করেন।",
            shortcutEn = "Key founder: Chandragupta Maurya established the Mauryan line.",
            shortcutBn = "মনে রাখার টিপস: মৌর্য রাজবংশের প্রতিষ্ঠাতা হলেন প্রথম রাজা চন্দ্রগুপ্ত মৌর্য।",
            subject = "History",
            topic = "Ancient History",
            importance = 5,
            year = "SSC CGL 2023"
        ),
        Question(
            id = "q7",
            textEn = "Which Article of the Indian Constitution outlines the Right to Equality?",
            textBn = "ভারতীয় সংবিধানের কোন অনুচ্ছেদটি সাম্যের অধিকারের রূপরেখা দেয়?",
            optionsEn = listOf("Article 14-18", "Article 19", "Article 21", "Article 32"),
            optionsBn = listOf("অনুচ্ছেদ ১৪-১৮", "অনুচ্ছেদ ১৯", "অনুচ্ছেদ ২১", "অনুচ্ছেদ ৩২"),
            correctIndex = 0,
            explanationEn = "Articles 14 to 18 of the Constitution of India deal with the Right to Equality, which is a fundamental right.",
            explanationBn = "ভারতীয় সংবিধানের ১৪ থেকে ১৮ নম্বর অনুচ্ছেদগুলি সাম্যের অধিকারের সাথে সম্পর্কিত, যা একটি গুরুত্বপূর্ণ মৌলিক অধিকার।",
            shortcutEn = "Article 14 = Equal treat under law.",
            shortcutBn = "মনে রাখার কৌশল: ১৪ নং অনুচ্ছেদে আইনের চোখে সবাই সমান বলা হয়েছে (১৪-১৮ হলো সাম্যের ক্ষেত্র)।",
            subject = "Polity",
            topic = "Indian Constitution",
            importance = 5,
            year = "UPSC Prelims 2021"
        ),
        Question(
            id = "q8",
            textEn = "Pointing to a man, a woman said, 'His mother is the only daughter of my mother.' How is the woman related to the man?",
            textBn = "এক ব্যক্তির দিকে ইঙ্গিত করে এক মহিলা বললেন, 'ওঁর মা হলেন আমার মায়ের একমাত্র কন্যা।' মহিলাটি ওই ব্যক্তির কে হন?",
            optionsEn = listOf("Mother", "Sister", "Grandmother", "Daughter"),
            optionsBn = listOf("মা", "বোন", "দিদিমা", "কন্যা"),
            correctIndex = 0,
            explanationEn = "The only daughter of the woman's mother is the woman herself. Since that daughter is the man's mother, the woman is the man's mother.",
            explanationBn = "মহিলার মায়ের একমাত্র কন্যা হলেন ওই মহিলা নিজেই। যেহেতু তিনিই ব্যক্তিটির মা, সেহেতু মহিলাটি হলেন ব্যক্তিটির মা বা জননী।",
            shortcutEn = "Trace back: 'Only daughter of my mother' = Self. So Man's mother = Self.",
            shortcutBn = "রক্তের সম্পর্ক শর্টকাট: 'আমার মায়ের একমাত্র মেয়ে' = আমি নিজে। সুতরাং লোকটির মা হলাম নিজেই।",
            subject = "Reasoning",
            topic = "Blood Relations",
            importance = 4,
            year = "RRB NTPC 2021"
        ),
        Question(
            id = "q9",
            textEn = "What does CRR stand for in banking terminology?",
            textBn = "ব্যাংকিং পরিভাষায় CRR-এর পূর্ণরূপ কী?",
            optionsEn = listOf("Cash Reserve Ratio", "Credit Reserve Rate", "Currency Ratio Requirement", "Cash Return Rate"),
            optionsBn = listOf("ক্যাশ রিজার্ভ রেশিও", "ক্রেডিট রিজার্ভ রেট", "কারেন্সি রেশিও রিকোয়ারমেন্ট", "ক্যাশ রিটার্ন রেট"),
            correctIndex = 0,
            explanationEn = "CRR stands for Cash Reserve Ratio. It is a specified minimum fraction of total deposits commercial banks must keep with RBI.",
            explanationBn = "CRR বা Cash Reserve Ratio (নগদ সংরক্ষণ অনুপাত) বাণিজ্যিক ব্যাঙ্কগুলির জন্য একটি বাধ্যতামূলক তহবিল যা আরবিআই-এর কাছে জমা রাখতে হয়।",
            shortcutEn = "Reserve Cash: CRR = Cash Reserve.",
            shortcutBn = "ব্যাংক শর্টকার্ট: সিআরআর মানে জমা নগদের অনুপাত বা ক্যাশ রিজার্ভ রেশিও।",
            subject = "Banking Awareness",
            topic = "Banking Terms",
            importance = 4,
            year = "IBPS PO 2022"
        ),
        Question(
            id = "q10",
            textEn = "A can complete a work in 12 days and B can do it in 15 days. If they work together, in how many days can they complete the work?",
            textBn = "A একটি কাজ ১২ দিনে এবং B কাজটি ১৫ দিনে সম্পন্ন করতে পারে। তারা একসাথে কাজ করলে কত দিনে কাজটি সম্পন্ন হবে?",
            optionsEn = listOf("6.67 days", "5.5 days", "7 days", "8 days"),
            optionsBn = listOf("৬.৬৭ দিন", "৫.৫ দিন", "৭ দিন", "৮ দিন"),
            correctIndex = 0,
            explanationEn = "Together 1-day work = 1/12 + 1/15 = (5+4)/60 = 9/60 = 3/20. Total days = 20/3 = 6.67 days.",
            explanationBn = "একত্রে ১ দিনে কাজের গতি = ১/১২ + ১/১৫ = ৯/৬০ = ৩/২০ অংশ। মোট দিন লাগবে ২০/৩ = ৬.৬৭ দিন।",
            shortcutEn = "Shortcut product sum formula: (A * B) / (A + B) = (12 * 15) / (12 + 15) = 180 / 27 = 6.67 days.",
            shortcutBn = "গুণফল/যোগফল শর্টকাট: (A * B) / (A + B) = (১২ * ১৫) / (১২ + ১৫) = ১৮০ / ২৭ = ৬.৬৭ দিন।",
            subject = "Mathematics",
            topic = "Time & Work",
            importance = 5,
            year = "SSC CHSL 2022"
        ),
        Question(
            id = "q11",
            textEn = "Which organelle is known as the powerhouse of the cell?",
            textBn = "কোন অঙ্গাণুকে কোষের শক্তিঘর বলা হয়?",
            optionsEn = listOf("Nucleus", "Mitochondria", "Ribosome", "Golgi Apparatus"),
            optionsBn = listOf("নিউক্লিয়াস", "মাইটোকন্ড্রিয়া", "রাইবোজোম", "গলগি বডি"),
            correctIndex = 1,
            explanationEn = "Mitochondria are known as the powerhouses of the cell because they produce energy in the form of ATP molecules.",
            explanationBn = "মাইটোকন্ড্রিয়াকে কোষের শক্তিঘর বলা হয় কারণ এটি খাদ্য জারিত করে শ্বসন প্রক্রিয়ার মাধ্যমে ATP শক্তি উৎপন্ন করে।",
            shortcutEn = "Powerhouse = Mitochondria (produces ATP).",
            shortcutBn = "জৈব টিপস: শক্তিঘর = মাইটোকন্ড্রিয়া (যেখানে এটিপি তৈরি হয়)।",
            subject = "Science",
            topic = "Cells & Life",
            importance = 4,
            year = "Railway Group D 2022"
        ),
        Question(
            id = "q12",
            textEn = "Choose the correct synonym of the word 'ABANDON'.",
            textBn = "'ABANDON' শব্দটির সঠিক সমার্থক শব্দ (Synonym) নির্বাচন করুন।",
            optionsEn = listOf("Forsake", "Maintain", "Keep", "Adopt"),
            optionsBn = listOf("Forsake (পরিত্যাগ করা)", "Maintain (বজায় রাখা)", "Keep (রাখা)", "Adopt (গ্রহণ করা)"),
            correctIndex = 0,
            explanationEn = "To abandon means to leave completely or desert, which corresponds to 'forsake'.",
            explanationBn = "Abandon শব্দের অর্থ পুরোপুরি বর্জন, বিসর্জন বা পরিত্যাগ করা, যা 'forsake' শব্দের সাথে সরাসরি মিলে যায়।",
            shortcutEn = "Abandon = Leave = Desert = Forsake.",
            shortcutBn = "শব্দকোষ টিপস: Abandon ও Forsake উভয়ের অর্থই হলো ত্যাগ বা বর্জন করা।",
            subject = "English",
            topic = "Vocabulary",
            importance = 3,
            year = "SSC MTS 2021"
        ),
        Question(
            id = "q13",
            textEn = "Which is the longest river in India?",
            textBn = "ভারতের দীর্ঘতম নদী কোনটি?",
            optionsEn = listOf("Ganga", "Godavari", "Yamuna", "Narmada"),
            optionsBn = listOf("গঙ্গা", "গোদাবরী", "যমুনা", "নর্মদা"),
            correctIndex = 0,
            explanationEn = "The Ganga is the longest river in India, flowing over 2,525 km of length from the Gangotri glacier.",
            explanationBn = "গঙ্গা হলো ভারতের প্রধান ও দীর্ঘতম নদী যার মোট প্রবাহপথের দৈর্ঘ্য প্রায় ২,৫২৫ কিলোমিটার।",
            shortcutEn = "National River: Ganga is longest (2525 km).",
            shortcutBn = "ভৌগোলিক তথ্য: ভারতের বৃহত্তম এবং দীর্ঘতম নদী হলো গঙ্গা (২,৫২৫ কিমি)।",
            subject = "Geography",
            topic = "Indian Rivers",
            importance = 5,
            year = "WB Police 2023"
        ),
        Question(
            id = "q14",
            textEn = "What is the SI unit of Force?",
            textBn = "বলের এসআই (SI) একক কী?",
            optionsEn = listOf("Joule", "Watt", "Newton", "Pascal"),
            optionsBn = listOf("জুল", "ওয়াট", "নিউটন", "পাসকাল"),
            correctIndex = 2,
            explanationEn = "The international standard unit of Force is Newton, named after physicist Sir Isaac Newton.",
            explanationBn = "বলের এসআই বা আন্তর্জাতিক পরিমাপের একক হলো নিউটন (যা আইজ্যাক নিউটনের নামানুসারে স্বীকৃত)।",
            shortcutEn = "Force = Mass * Acceleration (Unit = Newton).",
            shortcutBn = "পদার্থবিজ্ঞান সূত্র: বল = ভর × ত্বরণ (বলের একক নিউটন, কাজের একক জুল)।",
            subject = "Science",
            topic = "Physics",
            importance = 4,
            year = "NDA Exam 2022"
        ),
        Question(
            id = "q15",
            textEn = "Who was the permanent Chairman of the Constituent Assembly of India?",
            textBn = "ভারতের গণপরিষদের স্থায়ী সভাপতি কে ছিলেন?",
            optionsEn = listOf("Dr. B.R. Ambedkar", "Dr. Rajendra Prasad", "Jawaharlal Nehru", "Sardar Patel"),
            optionsBn = listOf("ডঃ বি.আর. আম্বেদকর", "ডঃ রাজেন্দ্র প্রসাদ", "জওহরলাল নেহরু", "সর্দার প্যাটেল"),
            correctIndex = 1,
            explanationEn = "Dr. Rajendra Prasad was elected as the permanent Chairman of the Constituent Assembly on December 11, 1946.",
            explanationBn = "১১ ডিসেম্বর, ১৯৪৬ সালে ভারতীয় গণপরিষদ ডঃ রাজেন্দ্র প্রসাদকে তাদের স্থায়ী সভাপতি হিসেবে নির্বাচিত করে।",
            shortcutEn = "Permanent Chair: Dr. Rajendra Prasad (Drafting Chair: Ambedkar).",
            shortcutBn = "সংবিধান টিপস: স্থায়ী সভাপতি রাজেন্দ্র প্রসাদ এবং ড্রাফটিং কমিটির প্রধান ছিলেন বি.আর আম্বেদকর।",
            subject = "Polity",
            topic = "Indian Constitution",
            importance = 5,
            year = "WBCS Prelims 2022"
        ),
        Question(
            id = "q16",
            textEn = "A sum of money doubles itself in 8 years at simple interest. What is the rate of interest per annum?",
            textBn = "সরল সুদে একটি মূলধন ৮ বছরে দ্বিগুণ হয়। বার্ষিক সুদের হার কত?",
            optionsEn = listOf("12.5%", "10%", "15%", "8%"),
            optionsBn = listOf("১২.৫%", "১০%", "১৫%", "৮%"),
            correctIndex = 0,
            explanationEn = "Doubles itself means Interest (I) equals Principal (P). Formula: I = P*R*T/100 -> P = P*R*8/100 -> R = 100/8 = 12.5%.",
            explanationBn = "দ্বিগুণ হওয়ার অর্থ হলো মোট সরল সুদ আসলের সমান। সূত্র: I = P*R*T/১০০ -> R = ১০০ / ৮ = ১২.৫%।",
            shortcutEn = "Interest Rate (R) for doubling: 100 / Years = 100 / 8 = 12.5%.",
            shortcutBn = "সরল সুদের শর্টকাট: দ্বিগুণ করার ক্ষেত্রে সুদের হার = ১০০ / বছর = ১০০ / ৮ = ১২.৫%।",
            subject = "Mathematics",
            topic = "Simple Interest",
            importance = 4,
            year = "SBI Clerk 2021"
        ),
        Question(
            id = "q17",
            textEn = "Statements: All pens are books. Some books are rulers. Conclusion I: Some pens are rulers. Conclusion II: Some rulers are books. Which follows?",
            textBn = "বিবৃতি: সব পেন বই। কিছু বই রুলার। সিদ্ধান্ত I: কিছু পেন রুলার। সিদ্ধান্ত II: কিছু রুলার বই। কোনটি প্রযোজ্য?",
            optionsEn = listOf("Only Conclusion II follows", "Only Conclusion I follows", "Both I and II follow", "Neither follows"),
            optionsBn = listOf("শুধুমাত্র সিদ্ধান্ত II প্রযোজ্য", "শুধুমাত্র সিদ্ধান্ত I প্রযোজ্য", "উভয় সিদ্ধান্তই প্রযোজ্য", "কোনটিই প্রযোজ্য নয়"),
            correctIndex = 0,
            explanationEn = "Conclusion II (Some rulers are books) directly follows from 'Some books are rulers' by converse conversion. Pen and Ruler have no clear overlap.",
            explanationBn = "'কিছু বই রুলার' থেকে সরাসরি 'কিছু রুলার বই' বিপরীতক্রমে প্রমাণিত হয়। তাই কেবল সিদ্ধান্ত II সত্য।",
            shortcutEn = "Syllogism: Converse of Some A is B is Some B is A.",
            shortcutBn = "রিজনিং টিপস: বিবৃতি থেকে সরাসরি 'বই ও রুলার' একে অপরকে খণ্ডন করে। পেন আর রুলার সরাসরি সম্পর্কিত নাও হতে পারে।",
            subject = "Reasoning",
            topic = "Syllogism",
            importance = 4,
            year = "SSC CGL 2022"
        ),
        Question(
            id = "q18",
            textEn = "Which country hosted the ICC Men's Cricket World Cup 2023?",
            textBn = "কোন দেশ আইসিসি পুরুষ ক্রিকেট বিশ্বকাপ ২০২৩ আয়োজন করেছিল?",
            optionsEn = listOf("India", "Australia", "England", "South Africa"),
            optionsBn = listOf("ভারত", "অস্ট্রেলিয়া", "ইংল্যান্ড", "দক্ষিণ আফ্রিকা"),
            correctIndex = 0,
            explanationEn = "India successfully hosted the entire ICC Men's Cricket World Cup 2023 tournament across various states.",
            explanationBn = "ভারত সম্পূর্ণ আইসিসি পুরুষ ক্রিকেট বিশ্বকাপ ২০২৩ এককভাবে নিখুঁতভাবে বিভিন্ন ক্রীড়াক্ষেত্রে আয়োজন করেছিল।",
            shortcutEn = "Host nation: India (Winner: Australia).",
            shortcutBn = "সাম্প্রতিক তথ্য: ২০২৩ ক্রিকেট বিশ্বকাপের আয়োজক দেশ ছিল ভারত এবং জয়ী দল অস্ট্রেলিয়া।",
            subject = "General Knowledge",
            topic = "Current Affairs",
            importance = 4,
            year = "WB Food SI 2023"
        ),
        Question(
            id = "q19",
            textEn = "Which banks are regulated directly by the Reserve Bank of India (RBI)?",
            textBn = "কোন ব্যাঙ্কগুলিকে সরাসরি ভারতীয় রিজার্ভ ব্যাঙ্ক (RBI) নিয়ন্ত্রণ করে?",
            optionsEn = listOf("Commercial Banks", "Cooperative Banks", "Regional Rural Banks", "All of the above"),
            optionsBn = listOf("বাণিজ্যিক ব্যাঙ্ক সমূহ", "সমবায় ব্যাঙ্ক সমূহ", "আঞ্চলিক গ্রামীণ ব্যাঙ্ক সমূহ", "উপরের সবগুলি"),
            correctIndex = 3,
            explanationEn = "The RBI is the apex monetary body of India, directly regulating Commercial, Cooperative, and Regional Rural Banks.",
            explanationBn = "রিজার্ভ ব্যাঙ্ক অব ইন্ডিয়া (RBI) ভারতের শীর্ষ কেন্দ্রীয় ব্যাঙ্ক হওয়ার কারণে বাণিজ্যিক, কো-অপারেটিভ ও গ্রামীণ সব ব্যাঙ্ক নিয়ন্ত্রণ করে।",
            shortcutEn = "Apex Bank: RBI rules all structural banks in India.",
            shortcutBn = "ব্যাংকিং টিপস: আরবিআই ভারতের শীর্ষ নিয়ামক সংস্থা, যা দেশের সব ব্যাঙ্ককে লাইসেন্স ও নিয়ন্ত্রণ দিয়ে থাকে।",
            subject = "Banking Awareness",
            topic = "Banking Terms",
            importance = 5,
            year = "SBI PO 2023"
        ),
        Question(
            id = "q20",
            textEn = "Which Indus site had a triple burial custom discovered by archeologists?",
            textBn = "সিন্ধু সভ্যতার কোন স্থানে যুগল বা ত্রিমুখী সমাধি (triple burial) ব্যবস্থার সন্ধান পেয়েছিলেন প্রত্নতত্ত্ববিদরা?",
            optionsEn = listOf("Lothal", "Ropar", "Banawali", "Sutkagendor"),
            optionsBn = listOf("লোথাল", "রোপার", "বানাওয়ালী", "সুতকাগেন্দর"),
            correctIndex = 0,
            explanationEn = "Lothal in Gujarat revealed instances of triple burial skeletons in a single grave, showing advanced funeral rites.",
            explanationBn = "গুজরাটের লোথালে একটি একক কবরে যুগল বা ৩ জনের কঙ্কাল পাওয়া গেছে, যা যুগল সমাধি সংস্কৃতির নিদর্শন দেয়।",
            shortcutEn = "Dock/Trade/Burial Center: Lothal.",
            shortcutBn = "হরপ্পা টিপস: সামুদ্রিক বাণিজ্য কেন্দ্র ও যুগল সমাধিস্থান দুই-ই ছিল লোথালে।",
            subject = "History",
            topic = "Indus Valley",
            importance = 5,
            year = "WBCS 2023"
        )
    )

    // --- Gemini REST API Actions ---
    suspend fun getGeminiAIResponse(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isBlank()) {
            return@withContext "API Configuration Notice:\n\nPlease set up your GEMINI_API_KEY inside the Secrets panel of Google AI Studio. This is running in developer demo mode.\n\nOffline Core Answer Explanation Suggestion:\nTo solve competitive exams successfully, review previous patterns (such as Percentage 25% value shifts), practice formulas regularly, and attempt mock tests!"
        }
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(text = prompt)
                    )
                )
            )
        )
        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response generated by the AI model. Please try again."
        } catch (e: Exception) {
            "AI Assistant Response (Simulation Offline Mode):\n\nUnfortunately, we encountered a connection issue: ${e.message ?: "Unknown Connection Error"}.\n\nTry revising percentages and historical structures in the meantime!"
        }
    }

    suspend fun solveQuestionAI(
        questionText: String,
        options: List<String>,
        isBengali: Boolean
    ): String {
        val langName = if (isBengali) "Bengali (বাংলা)" else "English"
        val prompt = """
            You are a premier tutor for Competitive Exams (competitive exam Coach).
            Solve this question step by step. Respond strictly in the $langName language.
            
            Question: $questionText
            Options: ${options.getOrNull(0) ?: ""}, ${options.getOrNull(1) ?: ""}, ${options.getOrNull(2) ?: ""}, ${options.getOrNull(3) ?: ""}
            
            Format your final response strictly with these headings:
            1. Correct Option (with letter A, B, C, or D)
            2. Detailed Step-by-Step Explanation
            3. Why other options are incorrect
            4. Shortcut formula or mnemonic tricks to solve within 30 seconds
        """.trimIndent()
        return getGeminiAIResponse(prompt)
    }

    suspend fun generateSimilarAIQuestions(
        topicName: String,
        isBengali: Boolean
    ): String {
        val langName = if (isBengali) "Bengali (বাংলা)" else "English"
        val prompt = """
            Generate 3 high-quality, exam-style Multiple Choice Questions (MCQs) for the topic: "$topicName" in $langName.
            Provide options, correct answer indicator, and comprehensive explanations for each.
            Focus on Railway and SSC CGL pattern questions.
        """.trimIndent()
        return getGeminiAIResponse(prompt)
    }

    suspend fun generateAIDevelStudyPlan(
        weakTopics: List<String>,
        isBengali: Boolean
    ): String {
        val langCode = if (isBengali) "Bengali" else "English"
        val topicsStr = weakTopics.joinToString(", ")
        val prompt = """
            Generate a rigorous 14-day Competitive Exam Study Plan tailored for the user's weak topics: [$topicsStr].
            Adopt the coaching system of Physics Wallah and Adda247.
            Draft specific mock checklists, daily concept study timings, and shortcut retention strategies.
            Respond in $langCode.
        """.trimIndent()
        return getGeminiAIResponse(prompt)
    }

    suspend fun extractQuestionsFromPDFText(
        rawText: String,
        isBengali: Boolean
    ): String {
        val prompt = """
            You are an expert OCR and Document Question Extractor.
            Parse this text from a competitive exam PDF and extract 3 valid MCQs.
            If the text is sparse, assume relevant questions and construct them beautifully.
            Respond in ${if (isBengali) "Bengali" else "English"}.
            
            Provide:
            - Question Text
            - Options A, B, C, D
            - Correct Answer
            - Easy Explanation
            
            Raw Text: $rawText
        """.trimIndent()
        return getGeminiAIResponse(prompt)
    }
}
