package com.example.data.repository

import com.example.R
import com.example.model.AudioTrackOption
import com.example.model.Episode
import com.example.model.Genre
import com.example.model.LiveCategory
import com.example.model.LiveChannel
import com.example.model.MediaType
import com.example.model.Season
import com.example.model.SubtitleTrack
import com.example.model.VodItem

/**
 * Built-in visual preview catalog (clearly marked isDemoPreview = true, streamUrl = null).
 * Does not fabricate fake streaming URLs; ready to be replaced or augmented by a legitimate
 * VOD provider via [com.example.data.remote.VodCatalogApi].
 */
object DemoCatalogDataSource {

    private val defaultSubtitles = listOf(
        SubtitleTrack(id = "sub_en", languageCode = "en", label = "English"),
        SubtitleTrack(id = "sub_fr", languageCode = "fr", label = "Français"),
        SubtitleTrack(id = "sub_ar", languageCode = "ar", label = "العربية")
    )

    private val defaultAudio = listOf(
        AudioTrackOption(id = "aud_en", languageCode = "en", label = "English (5.1)"),
        AudioTrackOption(id = "aud_fr", languageCode = "fr", label = "Français (Stereo)")
    )

    val previewItems: List<VodItem> = listOf(
        VodItem(
            id = "mov_event_horizon_rift",
            mediaType = MediaType.MOVIE,
            titleEn = "Beyond the Violet Rift",
            titleFr = "Au-delà de la Faille Violette",
            titleAr = "ما وراء الصدع البنفسجي",
            descriptionEn = "When a deep-space cartographer detects a harmonic signal from an uncharted nebula, she embarks on a solo descent across an obsidian world where time folds in reverse.",
            descriptionFr = "Lorsqu'une cartographe spatiale capte un signal harmonique venu d'une nébuleuse inexplorée, elle entame une descente solitaire sur un monde d'obsidienne où le temps s'inverse.",
            descriptionAr = "عندما تلتقط راسمة خرائط فضائية إشارة غامضة من سديم غير مكتشف، تنطلق في رحلة منفردة عبر عالم مظلم ينعكس فيه الزمن.",
            releaseYear = 2026,
            genres = listOf(Genre.SCI_FI, Genre.DRAMA),
            durationMinutes = 138,
            rating = 8.9,
            posterRes = R.drawable.img_hero_nebula,
            backdropRes = R.drawable.img_hero_nebula,
            cardGradientStart = 0xFF3E268A,
            cardGradientEnd = 0xFF0A3D5C,
            streamUrl = null,
            isDemoPreview = true,
            isFeatured = true,
            isTrending = true,
            isPopular = true,
            isRecommended = true,
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "mov_neon_rain_protocol",
            mediaType = MediaType.MOVIE,
            titleEn = "Neon Rain Protocol",
            titleFr = "Protocole Pluie Néon",
            titleAr = "بروتوكول مطر النيون",
            descriptionEn = "In a rain-drenched megacity of 2089, a memory auditor uncovers a suppressed archive that implicates the city's neural grid.",
            descriptionFr = "Dans une mégapole pluvieuse de 2089, un auditeur de souvenirs découvre une archive secrète impliquant le réseau neuronal de la ville.",
            descriptionAr = "في مدينة مستقبلية تغمرها الأمطار عام 2089، يكتشف مدقق ذكريات أرشيفاً سرياً يهدد الشبكة العصبية للمدينة.",
            releaseYear = 2025,
            genres = listOf(Genre.THRILLER, Genre.CRIME, Genre.SCI_FI),
            durationMinutes = 124,
            rating = 8.6,
            posterRes = R.drawable.img_poster_noir,
            backdropRes = R.drawable.img_poster_noir,
            cardGradientStart = 0xFF1F2B5E,
            cardGradientEnd = 0xFF0F4C5C,
            streamUrl = null,
            isDemoPreview = true,
            isTrending = true,
            isRecentlyAdded = true,
            isRecommended = true,
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "ser_sky_citadel",
            mediaType = MediaType.SERIES,
            titleEn = "Chronicles of the Floating Citadel",
            titleFr = "Chroniques de la Citadelle Flottante",
            titleAr = "سجلات القلعة العائمة",
            descriptionEn = "High above the misty valleys, rival guilds race to decode the luminous waterfalls powering the ancient sky sanctuary before its core fades.",
            descriptionFr = "Au-dessus des vallées brumeuses, des guildes rivales tentent de décoder les cascades lumineuses qui alimentent l'ancien sanctuaire céleste.",
            descriptionAr = "فوق الوديان الضبابية، تتسابق النقابات لفك شيفرة الشلالات المضيئة التي تغذي القلعة السماوية القديمة قبل خمود نواتها.",
            releaseYear = 2026,
            genres = listOf(Genre.FANTASY, Genre.ACTION),
            durationMinutes = 52,
            rating = 9.1,
            posterRes = R.drawable.img_poster_citadel,
            backdropRes = R.drawable.img_poster_citadel,
            cardGradientStart = 0xFF472578,
            cardGradientEnd = 0xFF005B7F,
            streamUrl = null,
            isDemoPreview = true,
            isFeatured = true,
            isPopular = true,
            isRecentlyAdded = true,
            isRecommended = true,
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(
                            id = "ep_citadel_1_1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            titleEn = "The Azure Cascade",
                            titleFr = "La Cascade Azur",
                            titleAr = "الشلال اللازوردي",
                            descriptionEn = "An apprentice archivist discovers a glowing resonance stone beneath the lower terraces.",
                            descriptionFr = "Une apprentie archiviste découvre une pierre de résonance lumineuse sous les terrasses inférieures.",
                            descriptionAr = "تكتشف متدربة في الأرشيف حجراً رناناً متوهجاً تحت الشرفات السفلى للقلعة.",
                            durationMinutes = 54,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        ),
                        Episode(
                            id = "ep_citadel_1_2",
                            seasonNumber = 1,
                            episodeNumber = 2,
                            titleEn = "Oath of the Storm Watch",
                            titleFr = "Le Serment des Veilleurs",
                            titleAr = "قسم حراس العاصفة",
                            descriptionEn = "The council convenes as the outer bridges begin to drift out of alignment.",
                            descriptionFr = "Le conseil se réunit alors que les ponts extérieurs commencent à dériver.",
                            descriptionAr = "يجتمع المجلس بينما تبدأ الجسور الخارجية بالانحراف عن مسارها.",
                            durationMinutes = 49,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        ),
                        Episode(
                            id = "ep_citadel_1_3",
                            seasonNumber = 1,
                            episodeNumber = 3,
                            titleEn = "Beneath the Obsidian Arch",
                            titleFr = "Sous l'Arche d'Obsidienne",
                            titleAr = "تحت قوس الأوبسيديان",
                            descriptionEn = "A daring descent reveals the forgotten engineers who built the sky spires.",
                            descriptionFr = "Une descente audacieuse révèle les ingénieurs oubliés qui ont bâti les flèches célestes.",
                            descriptionAr = "تكشف رحلة هبوط جريئة عن المهندسين المنسيين الذين شيدوا أبراج السماء.",
                            durationMinutes = 51,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        )
                    )
                ),
                Season(
                    seasonNumber = 2,
                    episodes = listOf(
                        Episode(
                            id = "ep_citadel_2_1",
                            seasonNumber = 2,
                            episodeNumber = 1,
                            titleEn = "Aether Awakening",
                            titleFr = "L'Éveil de l'Éther",
                            titleAr = "صحوة الأثير",
                            descriptionEn = "A second floating bastion emerges from the northern storm wall.",
                            descriptionFr = "Un second bastion flottant émerge du mur de tempête septentrional.",
                            descriptionAr = "يظهر حصن عائم ثانٍ من قلب جدار العاصفة الشمالي.",
                            durationMinutes = 56,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        ),
                        Episode(
                            id = "ep_citadel_2_2",
                            seasonNumber = 2,
                            episodeNumber = 2,
                            titleEn = "Glass Horizons",
                            titleFr = "Horizons de Verre",
                            titleAr = "آفاق زجاجية",
                            descriptionEn = "Alliances fracture as the guilds race toward the central prism.",
                            descriptionFr = "Les alliances se brisent alors que les guildes foncent vers le prisme central.",
                            descriptionAr = "تتصدع التحالفات مع تسابق النقابات نحو المنشور المركزي.",
                            durationMinutes = 52,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        )
                    )
                )
            ),
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "mov_silent_meridian",
            mediaType = MediaType.MOVIE,
            titleEn = "The Silent Meridian",
            titleFr = "Le Méridien Silencieux",
            titleAr = "خط الطول الصامت",
            descriptionEn = "A polar research crew loses satellite link during an unprecedented geomagnetic storm and must navigate 400 kilometers of shifting ice.",
            descriptionFr = "Une équipe de recherche polaire perd toute liaison satellite durant une tempête géomagnétique et doit traverser 400 kilomètres de glace mouvante.",
            descriptionAr = "يفقد فريق أبحاث قطبي الاتصال بالأقمار الصناعية خلال عاصفة مغناطيسية غير مسبوقة، ليخوض رحلة عبر 400 كيلومتر من الجليد المتحرك.",
            releaseYear = 2024,
            genres = listOf(Genre.THRILLER, Genre.DRAMA),
            durationMinutes = 116,
            rating = 8.2,
            posterRes = null,
            backdropRes = R.drawable.img_hero_nebula,
            cardGradientStart = 0xFF15385A,
            cardGradientEnd = 0xFF0C1829,
            isTrending = true,
            isPopular = true,
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "mov_solaris_archive",
            mediaType = MediaType.MOVIE,
            titleEn = "Solaris Archive",
            titleFr = "L'Archive Solaris",
            titleAr = "أرشيف سولاريس",
            descriptionEn = "An intimate visual essay following astrophysicists capturing the first high-resolution images of exoplanet atmospheres.",
            descriptionFr = "Un essai visuel captivant suivant des astrophysiciens qui capturent les premières images haute résolution d'atmosphères d'exoplanètes.",
            descriptionAr = "عمل وثائقي بصري يرافق علماء الفيزياء الفلكية أثناء التقاط أولى الصور عالية الدقة لأغلفة الكواكب الخارجية.",
            releaseYear = 2026,
            genres = listOf(Genre.DOCUMENTARY, Genre.SCI_FI),
            durationMinutes = 94,
            rating = 8.5,
            posterRes = null,
            backdropRes = R.drawable.img_hero_nebula,
            cardGradientStart = 0xFF2B1C57,
            cardGradientEnd = 0xFF1A3A4A,
            isRecentlyAdded = true,
            isRecommended = true,
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "mov_velvet_shadow",
            mediaType = MediaType.MOVIE,
            titleEn = "Velvet Shadow",
            titleFr = "Ombre de Velours",
            titleAr = "ظل المخمل",
            descriptionEn = "A master art restorer in Tangier realizes the 17th-century canvas in her studio hides coordinates to a sunken Mediterranean fleet.",
            descriptionFr = "Une restauratrice d'art à Tanger découvre qu'une toile du XVIIe siècle dissimule les coordonnées d'une flotte engloutie.",
            descriptionAr = "تكتشف مرممة لوحات فنية في طنجة أن لوحة من القرن السابع عشر تخفي إحداثيات أسطول غارق في المتوسط.",
            releaseYear = 2025,
            genres = listOf(Genre.ACTION, Genre.CRIME),
            durationMinutes = 128,
            rating = 8.4,
            posterRes = null,
            backdropRes = R.drawable.img_poster_noir,
            cardGradientStart = 0xFF4A1D42,
            cardGradientEnd = 0xFF1A1F38,
            isTrending = true,
            isRecentlyAdded = true,
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "mov_starlight_atelier",
            mediaType = MediaType.MOVIE,
            titleEn = "Starlight Atelier",
            titleFr = "L'Atelier des Étoiles",
            titleAr = "مرسم ضوء النجوم",
            descriptionEn = "An animated fable about a young clockmaker who repairs fallen constellations inside a mountain workshop.",
            descriptionFr = "Une fable animée sur un jeune horloger qui répare les constellations tombées dans un atelier perché en montagne.",
            descriptionAr = "حكاية رسوم متحركة عن صانع ساعات شاب يصلح الأبراج السماوية المتساقطة داخل ورشة جبلية.",
            releaseYear = 2026,
            genres = listOf(Genre.ANIMATION, Genre.FANTASY),
            durationMinutes = 98,
            rating = 8.7,
            posterRes = null,
            backdropRes = R.drawable.img_poster_citadel,
            cardGradientStart = 0xFF28357A,
            cardGradientEnd = 0xFF0E6178,
            isRecentlyAdded = true,
            isRecommended = true,
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "ser_glass_syndicate",
            mediaType = MediaType.SERIES,
            titleEn = "The Glass Syndicate",
            titleFr = "Le Syndicat de Verre",
            titleAr = "نقابة الزجاج",
            descriptionEn = "Two forensic accountants untangle a global shipping network whose manifests rewrite themselves every midnight.",
            descriptionFr = "Deux auditeurs financiers démêlent un réseau maritime mondial dont les manifestes se réécrivent chaque nuit.",
            descriptionAr = "يفكك مدققان ماليان شبكة شحن عالمية تتغير سجلاتها الغامضة عند منتصف كل ليلة.",
            releaseYear = 2025,
            genres = listOf(Genre.CRIME, Genre.THRILLER, Genre.DRAMA),
            durationMinutes = 48,
            rating = 8.8,
            posterRes = R.drawable.img_poster_noir,
            backdropRes = R.drawable.img_poster_noir,
            cardGradientStart = 0xFF1D2440,
            cardGradientEnd = 0xFF3E245C,
            isPopular = true,
            isTrending = true,
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(
                            id = "ep_glass_1_1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            titleEn = "Phantom Manifest",
                            titleFr = "Manifeste Fantôme",
                            titleAr = "البيان الشبح",
                            descriptionEn = "Container 404 vanishes between Rotterdam and Marseille.",
                            descriptionFr = "Le conteneur 404 disparaît entre Rotterdam et Marseille.",
                            descriptionAr = "تختفي الحاوية رقم 404 بين روتردام ومرسيليا.",
                            durationMinutes = 47,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        ),
                        Episode(
                            id = "ep_glass_1_2",
                            seasonNumber = 1,
                            episodeNumber = 2,
                            titleEn = "Zero Ledger",
                            titleFr = "Grand Livre Zéro",
                            titleAr = "السجل الصفري",
                            descriptionEn = "A hidden server room in Geneva reveals a second set of books.",
                            descriptionFr = "Une salle serveur cachée à Genève révèle une double comptabilité.",
                            descriptionAr = "تكشف غرفة خوادم سرية في جنيف عن دفاتر حسابات مزدوجة.",
                            durationMinutes = 49,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        )
                    )
                )
            ),
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "ser_orbital_nine",
            mediaType = MediaType.SERIES,
            titleEn = "Orbital Nine",
            titleFr = "Orbite Neuf",
            titleAr = "المدار التاسع",
            descriptionEn = "Aboard a modular research ring orbiting Europa, nine specialists investigate an impossible thermal bloom beneath the ice crust.",
            descriptionFr = "À bord d'une station orbitale autour d'Europe, neuf spécialistes enquêtent sur une anomalie thermique sous la croûte glaciaire.",
            descriptionAr = "على متن محطة مدارية حول القمر يوروبا، يحقق تسعة علماء في توهج حراري غامض تحت القشرة الجليدية.",
            releaseYear = 2026,
            genres = listOf(Genre.SCI_FI, Genre.THRILLER),
            durationMinutes = 46,
            rating = 8.9,
            posterRes = null,
            backdropRes = R.drawable.img_hero_nebula,
            cardGradientStart = 0xFF10375E,
            cardGradientEnd = 0xFF392373,
            isPopular = true,
            isRecentlyAdded = true,
            isRecommended = true,
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(
                            id = "ep_orb_1_1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            titleEn = "Subsurface Echo",
                            titleFr = "Écho Souterrain",
                            titleAr = "صدى الأعماق",
                            descriptionEn = "Sonar probes detect rhythmic pulses 14 kilometers below the surface.",
                            descriptionFr = "Les sondes sonar captent des impulsions rythmiques à 14 km sous la glace.",
                            descriptionAr = "تلتقط المجسات الصوتية نبضات منتظمة على عمق 14 كيلومتراً تحت الجليد.",
                            durationMinutes = 46,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        ),
                        Episode(
                            id = "ep_orb_1_2",
                            seasonNumber = 1,
                            episodeNumber = 2,
                            titleEn = "Thermal Drift",
                            titleFr = "Dérive Thermique",
                            titleAr = "الانجراف الحراري",
                            descriptionEn = "Communication arrays lock onto an ancient oceanic current.",
                            descriptionFr = "Les antennes se verrouillent sur un courant océanique ancien.",
                            descriptionAr = "تتركز أجهزة الاتصال على تيار محيطي قديم.",
                            durationMinutes = 45,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        )
                    )
                )
            ),
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "ser_atlas_of_wonders",
            mediaType = MediaType.SERIES,
            titleEn = "Atlas of Hidden Worlds",
            titleFr = "Atlas des Mondes Cachés",
            titleAr = "أطلس العوالم الخفية",
            descriptionEn = "A breathtaking nature documentary series exploring subterranean caves, bioluminescent reefs, and cloud forests.",
            descriptionFr = "Une série documentaire époustouflante explorant grottes souterraines, récifs bioluminescents et forêts de nuages.",
            descriptionAr = "سلسلة وثائقية مذهلة تستكشف الكهوف الجوفية والشعاب المرجانية المضيئة وغابات السحاب.",
            releaseYear = 2025,
            genres = listOf(Genre.DOCUMENTARY),
            durationMinutes = 42,
            rating = 9.0,
            posterRes = null,
            backdropRes = R.drawable.img_poster_citadel,
            cardGradientStart = 0xFF0A4D59,
            cardGradientEnd = 0xFF1D2B4F,
            isPopular = true,
            isRecommended = true,
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(
                            id = "ep_atlas_1_1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            titleEn = "Bioluminescent Depths",
                            titleFr = "Profondeurs Bioluminescentes",
                            titleAr = "الأعماق المضيئة",
                            descriptionEn = "Diving into twilight coral canyons illuminated by living light.",
                            descriptionFr = "Plongée dans les canyons coralliens éclairés par la bioluminescence.",
                            descriptionAr = "غوص في الأخاديد المرجانية المضاءة بالكائنات الحية.",
                            durationMinutes = 44,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        )
                    )
                )
            ),
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "ser_echoes_of_cordoba",
            mediaType = MediaType.SERIES,
            titleEn = "Echoes of the Observatory",
            titleFr = "Échos de l'Observatoire",
            titleAr = "أصداء المرصد",
            descriptionEn = "An acclaimed historical drama tracing astronomers, translators, and builders across centuries of shared discovery.",
            descriptionFr = "Un drame historique salué retraçant astronomes, traducteurs et bâtisseurs à travers les siècles.",
            descriptionAr = "دراما تاريخية مشوقة تروي قصص الفلكيين والمترجمين والمعماريين عبر قرون من الاكتشاف المشترك.",
            releaseYear = 2024,
            genres = listOf(Genre.DRAMA),
            durationMinutes = 55,
            rating = 8.7,
            posterRes = null,
            backdropRes = R.drawable.img_poster_citadel,
            cardGradientStart = 0xFF453120,
            cardGradientEnd = 0xFF1E263D,
            isPopular = true,
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(
                            id = "ep_obs_1_1",
                            seasonNumber = 1,
                            episodeNumber = 1,
                            titleEn = "The Brass Astrolabe",
                            titleFr = "L'Astrolabe de Laiton",
                            titleAr = "الإسطرلاب النحاسي",
                            descriptionEn = "A young scholar arrives with a damaged star chart and a riddle.",
                            descriptionFr = "Un jeune érudit arrive avec une carte céleste abîmée et une énigme.",
                            descriptionAr = "يصل باحث شاب حاملاً خريطة نجوم متضررة ولغزاً قديماً.",
                            durationMinutes = 55,
                            subtitleTracks = defaultSubtitles,
                            audioTracks = defaultAudio
                        )
                    )
                )
            ),
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        ),
        VodItem(
            id = "mov_kinetic_pulse",
            mediaType = MediaType.MOVIE,
            titleEn = "Velocity Zero",
            titleFr = "Vélocité Zéro",
            titleAr = "السرعة صفر",
            descriptionEn = "A high-octane heist thriller set aboard a transcontinental maglev express racing across midnight mountain viaducts.",
            descriptionFr = "Un thriller d'action haletant à bord d'un train à sustentation magnétique traversant les viaducs nocturnes.",
            descriptionAr = "فيلم إثارة وحركة متسارع تدور أحداثه على متن قطار مغناطيسي فائق السرعة يعبر الجسور الجبلية ليلاً.",
            releaseYear = 2025,
            genres = listOf(Genre.ACTION, Genre.THRILLER),
            durationMinutes = 112,
            rating = 8.1,
            posterRes = null,
            backdropRes = R.drawable.img_poster_noir,
            cardGradientStart = 0xFF4F1D3A,
            cardGradientEnd = 0xFF152A4A,
            isPopular = true,
            isRecentlyAdded = true,
            subtitleTracks = defaultSubtitles,
            audioTracks = defaultAudio
        )
    )

    val previewChannels: List<LiveChannel> = listOf(
        LiveChannel(
            id = "ch_lumina_cinema",
            channelNumber = 101,
            callsign = "LUM1",
            nameEn = "Lumina Cinema One",
            nameFr = "Lumina Cinéma 1",
            nameAr = "لومينا سينما 1",
            currentProgramEn = "Directors Spotlight: Modern Sci-Fi",
            currentProgramFr = "Focus Réalisateurs : Sci-Fi Moderne",
            currentProgramAr = "أضواء على المخرجين: الخيال العلمي الحديث",
            nextProgramEn = "Midnight Noir Marathon",
            nextProgramFr = "Marathon Film Noir de Minuit",
            nextProgramAr = "ماراثون أفلام النوار الليلي",
            category = LiveCategory.CINEMA,
            primaryColorHex = 0xFF7C5CFF,
            secondaryColorHex = 0xFF281F54,
            resolutionLabel = "4K UHD"
        ),
        LiveChannel(
            id = "ch_global_news",
            channelNumber = 102,
            callsign = "GNN",
            nameEn = "Global Horizon News",
            nameFr = "Horizon Info Monde",
            nameAr = "أخبار الأفق العالمي",
            currentProgramEn = "World Evening Briefing",
            currentProgramFr = "Le Grand Journal du Soir",
            currentProgramAr = "النشرة المسائية العالمية",
            nextProgramEn = "Tech & Innovation Desk",
            nextProgramFr = "Chronique Tech & Innovation",
            nextProgramAr = "ملف التقنية والابتكار",
            category = LiveCategory.NEWS,
            primaryColorHex = 0xFF00D4FF,
            secondaryColorHex = 0xFF0B2F42,
            resolutionLabel = "FHD"
        ),
        LiveChannel(
            id = "ch_arena_sports",
            channelNumber = 103,
            callsign = "ARNA",
            nameEn = "Arena Prime Sports",
            nameFr = "Arena Sports Prime",
            nameAr = "أرينا سبورتس برايم",
            currentProgramEn = "Champions Studio Live",
            currentProgramFr = "Studio Champions en Direct",
            currentProgramAr = "استوديو الأبطال المباشر",
            nextProgramEn = "Motorsport Paddock Pass",
            nextProgramFr = "Coulisses Sports Mécaniques",
            nextProgramAr = "جولة سباقات المحركات",
            category = LiveCategory.SPORTS,
            primaryColorHex = 0xFF22D39B,
            secondaryColorHex = 0xFF0B382D,
            resolutionLabel = "4K HDR"
        ),
        LiveChannel(
            id = "ch_cosmos_science",
            channelNumber = 104,
            callsign = "CSMS",
            nameEn = "Cosmos & Science",
            nameFr = "Cosmos & Science",
            nameAr = "الكون والعلوم",
            currentProgramEn = "Deep Telescope Chronicles",
            currentProgramFr = "Chroniques des Grands Télescopes",
            currentProgramAr = "حكايات التلسكوبات العميقة",
            nextProgramEn = "Quantum Frontiers",
            nextProgramFr = "Frontières Quantiques",
            nextProgramAr = "آفاق فيزياء الكم",
            category = LiveCategory.SCIENCE,
            primaryColorHex = 0xFF5C7CFF,
            secondaryColorHex = 0xFF17224D,
            resolutionLabel = "4K UHD"
        ),
        LiveChannel(
            id = "ch_terra_docs",
            channelNumber = 105,
            callsign = "TERA",
            nameEn = "Terra Documentary",
            nameFr = "Terra Documentaire",
            nameAr = "تيرا الوثائقية",
            currentProgramEn = "Oceans of Silence",
            currentProgramFr = "Océans de Silence",
            currentProgramAr = "محيطات الصمت",
            nextProgramEn = "Peaks of the Atlas",
            nextProgramFr = "Sommets de l'Atlas",
            nextProgramAr = "قمم جبال الأطلس",
            category = LiveCategory.DOCUMENTARY,
            primaryColorHex = 0xFF00B4D8,
            secondaryColorHex = 0xFF103240,
            resolutionLabel = "FHD"
        ),
        LiveChannel(
            id = "ch_pulse_music",
            channelNumber = 106,
            callsign = "PLSE",
            nameEn = "Pulse Live Acoustic",
            nameFr = "Pulse Sessions Live",
            nameAr = "نبض الموسيقى الحية",
            currentProgramEn = "Late Night Synth & Strings",
            currentProgramFr = "Nuit Synthé & Cordes",
            currentProgramAr = "أمسية الإيقاع والأوتار",
            nextProgramEn = "World Stage Sessions",
            nextProgramFr = "Scènes du Monde",
            nextProgramAr = "حفلات المسرح العالمي",
            category = LiveCategory.MUSIC,
            primaryColorHex = 0xFFFF528B,
            secondaryColorHex = 0xFF42142B,
            resolutionLabel = "HD"
        ),
        LiveChannel(
            id = "ch_nova_kids",
            channelNumber = 107,
            callsign = "NOVA",
            nameEn = "Nova Kids & Family",
            nameFr = "Nova Jeunesse",
            nameAr = "نوفا للأطفال والعائلة",
            currentProgramEn = "Starlight Tales",
            currentProgramFr = "Contes des Étoiles",
            currentProgramAr = "حكايات ضوء النجوم",
            nextProgramEn = "Origami Planet",
            nextProgramFr = "Planète Origami",
            nextProgramAr = "كوكب الأوريغامي",
            category = LiveCategory.KIDS,
            primaryColorHex = 0xFFFFC857,
            secondaryColorHex = 0xFF423210,
            resolutionLabel = "FHD"
        ),
        LiveChannel(
            id = "ch_cine_classics",
            channelNumber = 108,
            callsign = "CLS+",
            nameEn = "Cinema Noir & Classics",
            nameFr = "Cinéma Classiques",
            nameAr = "كلاسيكيات السينما",
            currentProgramEn = "Restored 4K Masterworks",
            currentProgramFr = "Chefs-d'œuvre Restaurés 4K",
            currentProgramAr = "روائع سينمائية مرممة 4K",
            nextProgramEn = "Golden Era Thrillers",
            nextProgramFr = "Thrillers de l'Âge d'Or",
            nextProgramAr = "أفلام الإثارة الكلاسيكية",
            category = LiveCategory.CINEMA,
            primaryColorHex = 0xFF9C7CFF,
            secondaryColorHex = 0xFF281D47,
            resolutionLabel = "4K"
        )
    )
}
