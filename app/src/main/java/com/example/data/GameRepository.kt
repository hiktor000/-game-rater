package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class GameRepository(private val gameDao: GameDao) {

    val allGames: Flow<List<GameEntity>> = gameDao.getAllGames()
    val allNews: Flow<List<NewsEntity>> = gameDao.getAllNews()
    val allNotifications: Flow<List<NotificationEntity>> = gameDao.getAllNotifications()
    val userProfile: Flow<UserProfileEntity?> = gameDao.getUserProfile()
    val allAchievements: Flow<List<AchievementEntity>> = gameDao.getAllAchievements()
    val favoriteIds: Flow<List<FavoriteEntity>> = gameDao.getFavorites()
    val viewHistory: Flow<List<ViewHistoryEntity>> = gameDao.getViewHistory()

    fun getGameById(id: Int): Flow<GameEntity?> = gameDao.getGameById(id)
    fun getReviewsForGame(gameId: Int): Flow<List<ReviewEntity>> = gameDao.getReviewsForGame(gameId)
    fun isFavorite(gameId: Int): Flow<Int> = gameDao.isFavorite(gameId)

    suspend fun insertGame(game: GameEntity): Long = gameDao.insertGame(game)
    suspend fun updateGame(game: GameEntity) = gameDao.updateGame(game)
    suspend fun deleteGame(game: GameEntity) = gameDao.deleteGame(game)

    suspend fun insertReview(review: ReviewEntity) = gameDao.insertReview(review)
    suspend fun updateReview(review: ReviewEntity) = gameDao.updateReview(review)
    suspend fun deleteReview(review: ReviewEntity) = gameDao.deleteReview(review)

    suspend fun insertNews(news: NewsEntity) = gameDao.insertNews(news)
    suspend fun updateNews(news: NewsEntity) = gameDao.updateNews(news)
    suspend fun deleteNews(news: NewsEntity) = gameDao.deleteNews(news)

    suspend fun insertNotification(notification: NotificationEntity) = gameDao.insertNotification(notification)
    suspend fun markAllNotificationsAsRead() = gameDao.markAllAsRead()

    suspend fun insertUserProfile(profile: UserProfileEntity) = gameDao.insertUserProfile(profile)
    suspend fun updateUserProfile(profile: UserProfileEntity) = gameDao.updateUserProfile(profile)

    suspend fun insertAchievement(achievement: AchievementEntity) = gameDao.insertAchievement(achievement)
    suspend fun updateAchievement(achievement: AchievementEntity) = gameDao.updateAchievement(achievement)

    suspend fun toggleFavorite(gameId: Int) {
        val favs = favoriteIds.first()
        val isFav = favs.any { it.gameId == gameId }
        if (isFav) {
            gameDao.deleteFavorite(FavoriteEntity(gameId))
        } else {
            gameDao.insertFavorite(FavoriteEntity(gameId))
        }
    }

    suspend fun addViewHistory(gameId: Int) {
        gameDao.insertViewHistory(ViewHistoryEntity(gameId = gameId, timestamp = System.currentTimeMillis()))
    }

    // Pre-populate Database with stunning starter games and info
    suspend fun prepopulateIfEmpty() {
        val existingGames = allGames.first()
        if (existingGames.isEmpty()) {
            // Seed Games
            val games = listOf(
                GameEntity(
                    title = "Cyberpunk 2077: Phantom Liberty",
                    arabicTitle = "سايبر بانك 2077: الحرية الفانتومية",
                    coverResId = "img_hero_banner_1783958480133", // uses generated banner as asset reference
                    bannerResId = "img_hero_banner_1783958480133",
                    description = "An action-adventure RPG expansion set in a dystopian Night City district. Play as mercenary V and embark on a high-stakes mission of espionage and survival.",
                    arabicDescription = "توسعة مغامرات وأكشن من نوع تقمص الأدوار (RPG) تدور في منطقة ديستوبية بمدينة نايت سيتي. العب بشخصية المرتزق V وانطلق في مهمة تجسس وبقاء عالية المخاطر.",
                    story = "V enters the walled-off city of Dogtown to rescue the NUSA President after Space Force One is shot down, unlocking a dark web of political secrets.",
                    arabicStory = "يدخل V مدينة دوجتاون المغلقة لإنقاذ رئيسة الولايات المتحدة الجديدة بعد إسقاط طائرتها الرئاسية، ليكتشف شبكة مظلمة من الأسرار السياسية.",
                    gameplay = "Refined first-person shooter action, hacking mechanics, unique cyberware builds, and tactical vehicular combat in a dense urban environment.",
                    arabicGameplay = "تصويب منظور شخص أول محسّن، ميكانيكيات اختراق متطورة، تعديلات سايبرانية فريدة، وقتال بالمركبات في بيئة حضرية معقدة وسريعة.",
                    developer = "CD Projekt Red",
                    publisher = "CD Projekt",
                    releaseYear = 2023,
                    ratingAge = "PEGI 18",
                    durationStory = 20,
                    durationComplete = 55,
                    sizeGb = 70.0,
                    platforms = "PC,PlayStation,Xbox",
                    languages = "Arabic,English,French,German,Spanish",
                    engine = "REDengine 4",
                    awards = "Best Narrative Expansion,Outstanding Visual Style",
                    arabicAwards = "أفضل توسعة قصصية، جائزة الأسلوب البصري المذهل",
                    scoreGraphics = 9.8,
                    scoreStory = 9.5,
                    scoreGameplay = 9.0,
                    scoreSound = 9.6,
                    scorePerformance = 8.5,
                    scoreAi = 8.0,
                    scoreReplayValue = 9.2,
                    scoreAverage = 9.1,
                    minCpu = "Intel Core i7-6700 / AMD Ryzen 5 1600",
                    minGpu = "NVIDIA GTX 1060 6GB / RX 580 8GB",
                    minRam = "12 GB RAM",
                    minStorage = "70 GB SSD",
                    recCpu = "Intel Core i7-12700 / AMD Ryzen 7 7800X3D",
                    recGpu = "NVIDIA RTX 3080 / RX 6800 XT",
                    recRam = "16 GB RAM",
                    recStorage = "70 GB SSDNVMe",
                    pros = "Stunning neon Ray-Tracing graphics|Incredible narrative and espionage theme|Phenomenal voice acting by Idris Elba and Keanu Reeves",
                    arabicPros = "رسومات نيون مذهلة مع تتبع الأشعة|قصة تجسس وتشويق سينمائية ممتازة|أداء صوتي أسطوري من إدريس إلبا وكيانو ريفز",
                    cons = "High system hardware requirements|Some minor bugs in crowded sectors",
                    arabicCons = "متطلبات تشغيل عالية جداً|بعض الأخطاء التقنية الطفيفة في المناطق المزدحمة",
                    isUpcoming = false,
                    isSuggested = true,
                    viewsCount = 1520,
                    trailerUrl = "https://www.youtube.com/watch?v=F7vI_1_vAas",
                    price = 29.99,
                    discountPercent = 15,
                    isCompleted = true
                ),
                GameEntity(
                    title = "Elden Ring: Shadow of the Erdtree",
                    arabicTitle = "إيلدن رينج: ظل شجرة إرد",
                    coverResId = "img_app_logo_1783958465198",
                    bannerResId = "img_hero_banner_1783958480133",
                    description = "An extraordinary Souls-like masterpiece. Guide the Tarnished through the Realm of Shadow on a journey full of mystery, fearsome bosses, and deeper lore.",
                    arabicDescription = "تحفة فنية فريدة من نوعها في ألعاب السولز. وجه شخصية الملوث (Tarnished) عبر أرض الظلال في رحلة مليئة بالأسرار، والزعماء المرعبين، والقصص العميقة.",
                    story = "Follow the footsteps of Miquella the Kind to unravel the dark history of Queen Marika and the hidden Realm of Shadow.",
                    arabicStory = "تتبع خطى ميكيلا الطيب لكشف التاريخ المظلم للملكة ماريكا وأرض الظلال الخفية.",
                    gameplay = "Challenging tactical combat, immense boss battles, customizable spell casting, deep weapons arsenal, and non-linear open world exploration.",
                    arabicGameplay = "قتال تكتيكي مليء بالتحدي، معارك زعماء أسطورية، إلقاء تعاويذ مخصص، ترسانة أسلحة عميقة، واستكشاف عالم مفتوح غير خطي.",
                    developer = "FromSoftware",
                    publisher = "Bandai Namco",
                    releaseYear = 2024,
                    ratingAge = "PEGI 16",
                    durationStory = 35,
                    durationComplete = 90,
                    sizeGb = 80.0,
                    platforms = "PC,PlayStation,Xbox",
                    languages = "English,French,Japanese,German,Spanish",
                    engine = "PhyreEngine",
                    awards = "Game of the Year Expansion,Best RPG Design",
                    arabicAwards = "جائزة أفضل توسعة للعام، أفضل تصميم لعبة RPG",
                    scoreGraphics = 9.5,
                    scoreStory = 9.3,
                    scoreGameplay = 9.9,
                    scoreSound = 9.7,
                    scorePerformance = 8.8,
                    scoreAi = 9.5,
                    scoreReplayValue = 9.8,
                    scoreAverage = 9.5,
                    minCpu = "Intel Core i5-8400 / AMD Ryzen 3 3300X",
                    minGpu = "NVIDIA GTX 1060 3GB / RX 580 4GB",
                    minRam = "12 GB RAM",
                    minStorage = "80 GB SSD",
                    recCpu = "Intel Core i7-8700K / AMD Ryzen 5 3600X",
                    recGpu = "NVIDIA GTX 1070 8GB / RX Vega 56 8GB",
                    recRam = "16 GB RAM",
                    recStorage = "80 GB SSD",
                    pros = "Masterful level design and world density|Epic bosses that test ultimate skill|Mesmerizing musical score and environment",
                    arabicPros = "تصميم مراحل أسطوري وعالم مترابط بعناية|زعماء مذهلون يختبرون مهاراتك الحقيقية|موسيقى ملحمية ساحرة تدمجك مع الأجواء",
                    cons = "High difficulty curve can frustrate casual players|Occasional frame-rate drops on PC",
                    arabicCons = "صعوبة اللعبة العالية قد تحبط اللاعبين المبتدئين|هبوط إطارات مفاجئ أحياناً على الحاسب الشخصي",
                    isUpcoming = false,
                    isSuggested = true,
                    viewsCount = 3100,
                    trailerUrl = "https://www.youtube.com/watch?v=qLZenOn7WUo",
                    price = 39.99,
                    discountPercent = 0,
                    isCompleted = false
                ),
                GameEntity(
                    title = "Resident Evil 4 Remake",
                    arabicTitle = "ريزيدنت إيفل 4: ريميك",
                    coverResId = "img_app_logo_1783958465198",
                    bannerResId = "img_hero_banner_1783958480133",
                    description = "Survival horror reimagined. Agent Leon S. Kennedy rescues the US President's daughter from a terrifying European cult in this high-tension action masterpiece.",
                    arabicDescription = "رعب البقاء بمنظور جديد تماماً. العميل ليون س. كينيدي يذهب لإنقاذ ابنة رئيس الولايات المتحدة من طائفة مرعبة في قرية أوروبية نائية في هذه التحفة السينمائية الحركية.",
                    story = "Six years after the Raccoon City disaster, Leon is sent to a secluded European village controlled by Los Illuminados to rescue Ashley Graham.",
                    arabicStory = "بعد مرور ست سنوات على كارثة مدينة راكون، يُرسل ليون إلى قرية أوروبية معزولة تسيطر عليها جماعة لوس إيلومينادوس لإنقاذ آشلي جراهام.",
                    gameplay = "Dynamic over-the-shoulder third-person shooting, knife parrying mechanics, resource management, and complex horror puzzles.",
                    arabicGameplay = "تصويب حركي متطور من فوق الكتف، ميزة صد الهجمات بالسكين، إدارة الموارد والذخيرة، وألغاز رعب كلاسيكية ذكية.",
                    developer = "Capcom",
                    publisher = "Capcom",
                    releaseYear = 2023,
                    ratingAge = "PEGI 18",
                    durationStory = 16,
                    durationComplete = 35,
                    sizeGb = 55.0,
                    platforms = "PC,PlayStation,Xbox,iPhone",
                    languages = "Arabic,English,Spanish,Japanese,Italian",
                    engine = "RE Engine",
                    awards = "Best Action Game,Outstanding Technical Achievement",
                    arabicAwards = "أفضل لعبة أكشن، جائزة الإنجاز التقني البصري",
                    scoreGraphics = 9.6,
                    scoreStory = 9.0,
                    scoreGameplay = 9.7,
                    scoreSound = 9.5,
                    scorePerformance = 9.3,
                    scoreAi = 8.9,
                    scoreReplayValue = 9.4,
                    scoreAverage = 9.3,
                    minCpu = "Intel Core i5-7500 / AMD Ryzen 3 1200",
                    minGpu = "NVIDIA GTX 1050 Ti 4GB / RX 560 4GB",
                    minRam = "8 GB RAM",
                    minStorage = "55 GB",
                    recCpu = "Intel Core i7-8700 / AMD Ryzen 5 3600",
                    recGpu = "NVIDIA GTX 1070 / RX 5700",
                    recRam = "16 GB RAM",
                    recStorage = "55 GB SSD",
                    pros = "Incredible pacing with intense survival action|Superb knife-parrying gameplay upgrades|Excellent atmospheric audio and creepy cult tension",
                    arabicPros = "وتيرة لعب سريعة وحماسية تبقيك على أعصابك|نظام صد بالسكين ممتع ومبتكر|أصوات محيطية مرعبة وبيئة رعب ممتازة",
                    cons = "Slightly shorter campaign than RPG standards|Some voice-acting changes compared to original",
                    arabicCons = "قصة قصيرة نسبياً مقارنة بألعاب تقمص الأدوار|تغير بعض الممثلين الصوتيين مقارنة باللعبة الأصلية",
                    isUpcoming = false,
                    isSuggested = false,
                    viewsCount = 1890,
                    trailerUrl = "https://www.youtube.com/watch?v=j5Xv2sV9Yis",
                    price = 59.99,
                    discountPercent = 50,
                    isCompleted = true
                ),
                GameEntity(
                    title = "God of War Ragnarök",
                    arabicTitle = "إله الحرب: راجناروك",
                    coverResId = "img_app_logo_1783958465198",
                    bannerResId = "img_hero_banner_1783958480133",
                    description = "An epic Norse mythology adventure. Join Kratos and Atreus on a mythical quest through the Nine Realms as Norse gods prepare for the ultimate battle of Ragnarök.",
                    arabicDescription = "ملحمة أسطورية مستوحاة من الأساطير الإسكندنافية. انضم إلى كراتوس وأتريوس في رحلة ملحمية عبر العوالم التسعة بينما تستعد الآلهة للمعركة النهائية: راجناروك.",
                    story = "Kratos and his growing son Atreus must explore each of the Nine Realms to find answers and prepare for the prophesied war that will end the world.",
                    arabicStory = "يجب على كراتوس وابنه اليافع أتريوس استكشاف العوالم التسعة بحثاً عن إجابات، والاستعداد للحرب المقدرة التي ستنهي العالم.",
                    gameplay = "Visceral combat with Leviathan Axe and Blades of Chaos, elemental attacks, dual character interactions, and smart structural puzzles.",
                    arabicGameplay = "قتال وحشي رائع بفأس الليفياثان ونصال الفوضى، هجمات سحرية، قتال مشترك بين كراتوس وأتريوس، وألغاز بيئية ذكية.",
                    developer = "Santa Monica Studio",
                    publisher = "Sony Interactive Entertainment",
                    releaseYear = 2022,
                    ratingAge = "PEGI 18",
                    durationStory = 25,
                    durationComplete = 60,
                    sizeGb = 85.0,
                    platforms = "PC,PlayStation",
                    languages = "Arabic,English,German,Spanish,Greek",
                    engine = "Proprietary Santa Monica Engine",
                    awards = "Best Game Direction,Outstanding Narrative Design,Best Audio Design",
                    arabicAwards = "جائزة أفضل إخراج، أفضل سرد قصصي، أفضل تصميم صوتي",
                    scoreGraphics = 9.7,
                    scoreStory = 9.8,
                    scoreGameplay = 9.5,
                    scoreSound = 9.9,
                    scorePerformance = 9.4,
                    scoreAi = 9.0,
                    scoreReplayValue = 8.8,
                    scoreAverage = 9.4,
                    minCpu = "Intel Core i5-4670K / AMD FX-8370",
                    minGpu = "NVIDIA GTX 1060 6GB / RX 570 8GB",
                    minRam = "8 GB RAM",
                    minStorage = "85 GB SSD",
                    recCpu = "Intel Core i7-7700K / AMD Ryzen 7 2700X",
                    recGpu = "NVIDIA RTX 2060 Super / RX 5700",
                    recRam = "16 GB RAM",
                    recStorage = "85 GB SSD",
                    pros = "Masterpiece storytelling with incredible emotional depth|Brutal and satisfying combat loop|Incredible audio orchestration and soundtrack",
                    arabicPros = "قصة مؤثرة بعمق وعلاقة عائلية أسطورية|نظام قتال وحشي وممتع للغاية بفأس كراتوس|أوركسترا موسيقية وتأثيرات صوتية مبهرة",
                    cons = "Pacing slows down in some secondary narrative arcs|A bit similar to the previous 2018 game formula",
                    arabicCons = "وتيرة القصة تتباطأ في بعض الفصول الفرعية|شبه كبير في أسلوب اللعب بالنسخة السابقة لعام 2018",
                    isUpcoming = false,
                    isSuggested = false,
                    viewsCount = 2800,
                    trailerUrl = "https://www.youtube.com/watch?v=hfJ4KmMCWgY",
                    price = 69.99,
                    discountPercent = 30,
                    isCompleted = true
                ),
                GameEntity(
                    title = "GTA VI (Grand Theft Auto 6)",
                    arabicTitle = "جي تي إيه 6 (قراند ثفت أوتو 6)",
                    coverResId = "img_hero_banner_1783958480133",
                    bannerResId = "img_hero_banner_1783958480133",
                    description = "The most anticipated game of the decade. Explore the neon-soaked streets of Vice City and beyond, in a sprawling state of Leonida, full of criminal enterprise.",
                    arabicDescription = "اللعبة الأكثر انتظاراً في العقد الحالي. استكشف شوارع فايس سيتي المليئة بأضواء النيون وخارجها، في ولاية ليونيدا الضخمة، المليئة بالنشاطات والسرقات والقصص الجريئة.",
                    story = "Follow the Bonnie and Clyde style duo, Lucia and Jason, as they navigate trust, betrayal, and high-octane crime in modern Leonida.",
                    arabicStory = "تتبع الثنائي المثير لوسيا وجيسون في علاقة حب وجريمة، وهما يواجهان الثقة والخيانة وعمليات السطو في ولاية ليونيدا العصرية.",
                    gameplay = "Unprecedented open-world simulation, advanced physics, dynamic AI crowds, intricate heist setups, and top-tier driving and shooting mechanics.",
                    arabicGameplay = "محاكاة عالم مفتوح غير مسبوقة، فيزيائية قيادة متقدمة، تفاعل ذكاء اصطناعي مذهل من المارة، وعمليات سطو معقدة وتخطيط ذكي.",
                    developer = "Rockstar Games",
                    publisher = "Take-Two Interactive",
                    releaseYear = 2026,
                    ratingAge = "PEGI 18",
                    durationStory = 45,
                    durationComplete = 120,
                    sizeGb = 150.0,
                    platforms = "PlayStation,Xbox",
                    languages = "English,French,German,Spanish,Arabic",
                    engine = "RAGE (Rockstar Advanced Game Engine)",
                    awards = "Most Anticipated Game",
                    arabicAwards = "اللعبة الأكثر انتظاراً للعام",
                    scoreGraphics = 10.0,
                    scoreStory = 9.8,
                    scoreGameplay = 9.9,
                    scoreSound = 10.0,
                    scorePerformance = 9.0,
                    scoreAi = 9.9,
                    scoreReplayValue = 10.0,
                    scoreAverage = 9.8,
                    minCpu = "Next-Gen Spec Required",
                    minGpu = "Next-Gen Spec Required",
                    minRam = "16 GB RAM",
                    minStorage = "150 GB NVMe SSD",
                    recCpu = "Next-Gen Recommended Spec",
                    recGpu = "Next-Gen Recommended Spec",
                    recRam = "24 GB RAM",
                    recStorage = "150 GB NVMe SSD",
                    pros = "Mind-blowing next-gen graphics and detailing|Unbelievable crowd AI density and realism|Vast, beautiful map with infinite replayability",
                    arabicPros = "رسومات جيل جديد تخطف الأنفاس وتفاصيل بيئية مجنونة|كثافة ذكاء اصطناعي وواقعية بشرية غير مسبوقة|خريطة ليونيدا شاسعة ومليئة بالنشاطات اللانهائية",
                    cons = "Requires high-end modern hardware|Not yet released on PC",
                    arabicCons = "تتطلب منصات الجيل الحالي الحديثة لتشغيلها|لم يتم إطلاقها بعد للحاسب الشخصي",
                    isUpcoming = true,
                    isSuggested = true,
                    viewsCount = 9999,
                    trailerUrl = "https://www.youtube.com/watch?v=QdBZY2fkU-0",
                    price = 79.99,
                    discountPercent = 0,
                    isCompleted = false
                ),
                GameEntity(
                    title = "EA Sports FC 24",
                    arabicTitle = "إي إيه سبورتس إف سي 24",
                    coverResId = "img_app_logo_1783958465198",
                    bannerResId = "img_hero_banner_1783958480133",
                    description = "The new era of football simulation. Introducing HyperMotionV and PlayStyles to deliver realistic animations and gameplay styles for the world's best athletes.",
                    arabicDescription = "العصر الجديد لمحاكاة كرة القدم الأكثر شهرة عالمياً. تقديم تقنية HyperMotionV وأساليب اللعب PlayStyles لتقديم حركات وواقعية مذهلة لأشهر لاعبي كرة القدم.",
                    story = "Experience the professional player or manager career modes, or build your ultimate squad to dominate online competitive leagues.",
                    arabicStory = "عش مسيرة لاعب أو مدير فني في أطوار المهنة، أو قم ببناء فريق أحلامك في طور ألتميت تيم للسيطرة على المنافسات العالمية.",
                    gameplay = "Extremely detailed 11v11 match simulation, realistic ball physics, tactical control over setups, and rich multiplayer competitive systems.",
                    arabicGameplay = "محاكاة مباريات 11 ضد 11 دقيقة للغاية، فيزيائية كرة واقعية تماماً، تحكم تكتيكي شامل بالخطط والمنافسات عبر الإنترنت.",
                    developer = "EA Vancouver",
                    publisher = "EA Sports",
                    releaseYear = 2023,
                    ratingAge = "PEGI 3",
                    durationStory = 50,
                    durationComplete = 300,
                    sizeGb = 45.0,
                    platforms = "PC,PlayStation,Xbox,Nintendo",
                    languages = "Arabic,English,French,Spanish,Italian",
                    engine = "Frostbite Engine",
                    awards = "Best Sports Game,Top Seller Worldwide",
                    arabicAwards = "أفضل لعبة رياضية، الأكثر مبيعاً عالمياً",
                    scoreGraphics = 8.9,
                    scoreStory = 6.0,
                    scoreGameplay = 8.5,
                    scoreSound = 9.2,
                    scorePerformance = 9.0,
                    scoreAi = 7.5,
                    scoreReplayValue = 9.5,
                    scoreAverage = 8.2,
                    minCpu = "Intel Core i5-6600K / AMD Ryzen 5 1600",
                    minGpu = "NVIDIA GTX 1050 Ti 4GB / RX 570 4GB",
                    minRam = "8 GB RAM",
                    minStorage = "50 GB SSD",
                    recCpu = "Intel Core i7-6700 / AMD Ryzen 7 2700X",
                    recGpu = "NVIDIA GTX 1660 / RX 5600 XT",
                    recRam = "12 GB RAM",
                    recStorage = "50 GB SSD",
                    pros = "Superb player motion simulation with HyperMotionV|Massive array of licensed clubs and tournaments|Highly competitive Ultimate Team mode",
                    arabicPros = "واقعية حركة ممتازة للاعبين عبر تقنية الهايبرموشن|حجم تراخيص أندية ودوريات ضخم جداً من حول العالم|طور ألتميت تيم تنافسي للغاية ومليء بالتحديثات",
                    cons = "Heavy focus on microtransactions in online mode|Limited improvements over the FIFA 23 formula",
                    arabicCons = "تركيز ثقيل على المشتريات والـ Microtransactions بالإنترنت|تحسينات محدودة مقارنة بالنسخة السابقة فيفا 23",
                    isUpcoming = false,
                    isSuggested = false,
                    viewsCount = 920,
                    trailerUrl = "https://www.youtube.com/watch?v=XhP3Xh4LOf8",
                    price = 69.99,
                    discountPercent = 70,
                    isCompleted = false
                )
            )

            for (game in games) {
                gameDao.insertGame(game)
            }

            // Seed User Profile
            val defaultProfile = UserProfileEntity(
                id = 1,
                username = "Ahmed Grairi",
                bio = "Professional Video Game Critic & UI Designer. I rate games based on graphics, storytelling, and mechanical integrity.",
                arabicBio = "ناقد ألعاب محترف ومصمم واجهات مستخدم. أقيم الألعاب بناءً على الجرافيكس والسرد القصصي والميكانيكيات.",
                profilePic = "avatar_1",
                level = 10,
                xp = 4200,
                nextLevelXp = 10000,
                completedCount = 24,
                reviewsCount = 4,
                locale = "ar" // default to Arabic for local audience
            )
            gameDao.insertUserProfile(defaultProfile)

            // Seed Achievements
            val achievements = listOf(
                AchievementEntity(
                    title = "First Blood",
                    arabicTitle = "الدم الأول",
                    description = "Write your very first game review on the platform.",
                    arabicDescription = "أضف أول مراجعة لعبة لك في المنصة.",
                    xpReward = 500,
                    isUnlocked = true,
                    iconName = "ic_achievement_first_blood",
                    unlockedAt = System.currentTimeMillis() - 86400000 * 3
                ),
                AchievementEntity(
                    title = "Critic Initiate",
                    arabicTitle = "ناقد مبتدئ",
                    description = "Review 10 different games in the database.",
                    arabicDescription = "قم بمراجعة 10 ألعاب مختلفة في قاعدة البيانات.",
                    xpReward = 1500,
                    isUnlocked = false,
                    iconName = "ic_achievement_critic_initiate"
                ),
                AchievementEntity(
                    title = "Horror Addict",
                    arabicTitle = "عاشق ألعاب الرعب",
                    description = "Review 5 survival horror games.",
                    arabicDescription = "قم بمراجعة 5 ألعاب رعب بقاء.",
                    xpReward = 2000,
                    isUnlocked = true,
                    iconName = "ic_achievement_horror_addict",
                    unlockedAt = System.currentTimeMillis() - 86400000
                ),
                AchievementEntity(
                    title = "RPG Grandmaster",
                    arabicTitle = "خبير ألعاب الـ RPG",
                    description = "Log more than 100 completion hours in Role Playing Games.",
                    arabicDescription = "سجل أكثر من 100 ساعة لعب مكتملة في ألعاب تقمص الأدوار.",
                    xpReward = 3000,
                    isUnlocked = false,
                    iconName = "ic_achievement_rpg_master"
                ),
                AchievementEntity(
                    title = "Action King",
                    arabicTitle = "ملك ألعاب الأكشن",
                    description = "Unlock 10 achievements in Action category games.",
                    arabicDescription = "افتح 10 إنجازات في ألعاب الأكشن والمغامرات.",
                    xpReward = 2500,
                    isUnlocked = false,
                    iconName = "ic_achievement_action"
                )
            )
            for (ach in achievements) {
                gameDao.insertAchievement(ach)
            }

            // Seed News
            val news = listOf(
                NewsEntity(
                    title = "Cyberpunk 2077 Sequel Code Name Orion Officially Enters Production",
                    arabicTitle = "تأكيد دخول الجزء الثاني من سايبربانك كود أوريون مرحلة الإنتاج الرسمي",
                    category = "News",
                    arabicCategory = "أخبار",
                    content = "CD Projekt Red developers have officially moved code name Orion, the highly anticipated sequel to Cyberpunk 2077, into active production phase. The studio will use Unreal Engine 5 to create a spectacular experience.",
                    arabicContent = "أعلن استوديو CD Projekt Red عن انتقال مشروع كود أوريون (Orion)، الجزء الثاني المرتقب للعبة سايبربانك 2077، إلى مرحلة التطوير والإنتاج النشط رسمياً. سيستخدم الاستوديو محرك Unreal Engine 5 لتقديم تجربة بصرية أسطورية.",
                    date = "2026-07-12",
                    gameId = 1,
                    imageResId = "img_hero_banner_1783958480133"
                ),
                NewsEntity(
                    title = "Steam Summer Sale: Massive discounts on Resident Evil 4 and Elden Ring!",
                    arabicTitle = "تخفيضات صيف ستيم: خصومات عملاقة على ريزيدنت إيفل 4 وإيلدن رينج!",
                    category = "Discount",
                    arabicCategory = "عروض وتخفيضات",
                    content = "Get ready gamers! The legendary Steam Summer Sale has officially started. You can now purchase Resident Evil 4 Remake with 50% discount and explore the Elden Ring Realm of Shadow at unprecedented prices.",
                    arabicContent = "استعدوا يا رفاق! بدأت تخفيضات صيف ستيم الأسطورية رسمياً. يمكنكم الآن شراء ريزيدنت إيفل 4 ريميك بخصم 50% واستكشاف ظل شجرة إرد بلعبة إيلدن رينج بأسعار غير مسبوقة.",
                    date = "2026-07-10",
                    discountPercent = 50,
                    gameId = 3,
                    imageResId = "img_app_logo_1783958465198"
                ),
                NewsEntity(
                    title = "Rockstar Games Releases Cinematic Screens for GTA VI",
                    arabicTitle = "روكستار جيمز تستعرض لقطات سينمائية جديدة ومبهرة للعبة GTA VI",
                    category = "Announcement",
                    arabicCategory = "إعلان رسمي",
                    content = "Rockstar Games has broken the internet yet again by uploading 4 high-definition screenshots of Lucia and Jason exploring Vice City. The lighting quality in RAGE engine looks phenomenally realistic.",
                    arabicContent = "أشعلت روكستار جيمز الحماس مرة أخرى بنشر 4 لقطات سينمائية بدقة فائقة تستعرض لوسيا وجيسون في فايس سيتي. واقعية الإضاءة والتفاصيل في محرك RAGE تبدو ثورية تماماً.",
                    date = "2026-07-09",
                    gameId = 5,
                    imageResId = "img_hero_banner_1783958480133"
                )
            )
            for (item in news) {
                gameDao.insertNews(item)
            }

            // Seed Reviews
            val reviews = listOf(
                ReviewEntity(
                    gameId = 1,
                    username = "Ahmed Grairi",
                    profilePic = "avatar_1",
                    scoreAverage = 9.5,
                    reviewText = "Phantom Liberty completely saves Cyberpunk 2077. Dogtown is an outstanding district with espionage mechanics that feel incredibly immersive. Idris Elba performs amazingly well. Strongly recommended!",
                    pros = "Phenomenal espionage plot|Unreal visuals in Dogtown|Amazing skill tree redesign",
                    cons = "High memory usage|Rare glitches in vehicle handling",
                    likesCount = 42,
                    isLikedByUser = true,
                    repliesJson = "V-Lover: Agreed! CD Projekt completely redeemed themselves!;MutedCritic: Cyberware system feels like a whole new game now."
                ),
                ReviewEntity(
                    gameId = 2,
                    username = "Ahmed Grairi",
                    profilePic = "avatar_1",
                    scoreAverage = 9.8,
                    reviewText = "This expansion is larger than most standalone AAA games. Shadow of the Erdtree features some of the hardest and most beautifully designed boss encounters in history. Absolute masterpiece.",
                    pros = "Mind-blowing map vertically|Extremely creative bosses|Excellent weapon variety",
                    cons = "Some bosses are extremely brutal|Requires high concentration",
                    likesCount = 89,
                    isLikedByUser = true,
                    repliesJson = "SoulsFan: Messmer kicked my butt for 3 hours straight! 10/10.;AshenOne: Pure genius level design."
                ),
                ReviewEntity(
                    gameId = 3,
                    username = "GamerCritic99",
                    profilePic = "avatar_2",
                    scoreAverage = 9.2,
                    reviewText = "An unbelievable remake. Capcom kept the nostalgic elements intact while making Leon Kennedy extremely agile. The knife parry is the best mechanic in survival horror history.",
                    pros = "Parry mechanic is perfect|Amazing visual atmospheric details|Pacing is lightning fast",
                    cons = "Ada Wong voice acting was a bit plain",
                    likesCount = 23,
                    isLikedByUser = false,
                    repliesJson = "ResidentX: Ada's voice grew on me after some play;Speedrunner: Knife only run is incredibly fun!"
                )
            )
            for (rev in reviews) {
                gameDao.insertReview(rev)
            }

            // Seed Notifications
            val notifications = listOf(
                NotificationEntity(
                    title = "GTA VI Page is Live!",
                    arabicTitle = "صفحة GTA VI أصبحت نشطة!",
                    description = "The most anticipated game of the decade, Grand Theft Auto VI, has been added. Compare it with existing titles now!",
                    arabicDescription = "تمت إضافة اللعبة الأكثر انتظاراً في العقد الحالي، جي تي إيه 6. قارنها مع بقية الألعاب الآن!",
                    type = "new_game"
                ),
                NotificationEntity(
                    title = "Special Discount Alert",
                    arabicTitle = "تنبيه تخفيضات خاصة",
                    description = "Resident Evil 4 Remake is now 50% off during the summer sales campaign!",
                    arabicDescription = "لعبة ريزيدنت إيفل 4 ريميك تتوفر الآن بخصم 50% بمناسبة حملة التخفيضات الصيفية!",
                    type = "discount"
                ),
                NotificationEntity(
                    title = "Review Liked!",
                    arabicTitle = "تم الإعجاب بمراجعتك!",
                    description = "User SoulsFan and 88 others liked your review on Elden Ring: Shadow of the Erdtree.",
                    arabicDescription = "أعجب المستخدم SoulsFan و 88 آخرين بمراجعتك للعبة إيلدن رينج: ظل شجرة إرد.",
                    type = "like"
                )
            )
            for (not in notifications) {
                gameDao.insertNotification(not)
            }
        }
    }
}
