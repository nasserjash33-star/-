package com.example.data

import com.example.R
import com.example.model.Product
import com.example.model.ProductCategory

object JashCatalog {
    val products: List<Product> = listOf(
        Product(
            id = "smartwatch_jash_pro",
            nameAr = "ساعة ذكية سبورت برو",
            subtitleAr = "شاشة AMOLED عالية الدقة • متابعة اللياقة والنبض",
            descriptionAr = "ساعة ذكية متطورة بتصميم عصري خفيف الوزن مع شاشة لمس فائقة الوضوح، مقاومة للماء والغبار مع بطارية تدوم حتى ١٠ أيام ودعم كامل للإشعارات العربية.",
            category = ProductCategory.WATCHES,
            priceSar = 259.0,
            originalPriceSar = 370.0,
            rating = 4.9,
            reviewCount = 412,
            isBestSeller = true,
            isFeaturedOffer = true,
            badgeAr = "خصم 30%",
            variants = listOf("أسود رياضي • ٤٤ مم", "فضي ستانلس • ٤٢ مم"),
            specs = listOf(
                "الشاشة" to "1.96 بوصة AMOLED سطوع عالٍ",
                "البطارية" to "تدوم حتى ١٠ أيام بشحنة واحدة",
                "مقاومة الماء" to "IP68 مقاوم للماء والغبار",
                "التوافق" to "Android & iOS بلوتوث 5.3"
            ),
            imageRes = R.drawable.img_prod_smartwatch
        ),
        Product(
            id = "earbuds_bluetooth_pro",
            nameAr = "سماعات بلوتوث عالية الجودة",
            subtitleAr = "عزل ضوضاء ذكي ANC • صوت نقي وشحن سريع",
            descriptionAr = "سماعات بلوتوث لاسلكية بتقنية عزل الضوضاء النشط وصوت ستيريو غني بالتفاصيل، تأتي مع علبة شحن ذكية تدوم حتى ٢٨ ساعة من الاستماع المتواصل وميكروفون مزدوج للمكالمات.",
            category = ProductCategory.ACCESSORIES,
            priceSar = 169.0,
            originalPriceSar = 229.0,
            rating = 4.8,
            reviewCount = 1250,
            isBestSeller = true,
            isFeaturedOffer = true,
            badgeAr = "خصم 26%",
            variants = listOf("أبيض لؤلؤي", "أسود مطفي"),
            specs = listOf(
                "البلوتوث" to "إصدار 5.3 استجابة فورية",
                "عزل الضوضاء" to "ANC ذكي للمكالمات والموسيقى",
                "البطارية" to "٢٨ ساعة مع علبة الشحن السريع",
                "الضمان" to "ضمان استبدال لمدة عامين من JASH.COM"
            ),
            imageRes = R.drawable.img_prod_earbuds
        ),
        Product(
            id = "smartphone_jash_ultra",
            nameAr = "هاتف ذكي برو ماكس 5G",
            subtitleAr = "ذاكرة 256 جيجا • كاميرا احترافية ثلاثية",
            descriptionAr = "هاتف ذكي بأداء فائق وشاشة سريعة التردد ١٢٠ هرتز مع ثلاث كاميرات بدقة عالية للتصوير الليلي وبطارية ضخمة 5000 مللي أمبير تدعم الشحن الفائق.",
            category = ProductCategory.ACCESSORIES,
            priceSar = 752.0,
            originalPriceSar = 940.0,
            rating = 4.85,
            reviewCount = 580,
            isBestSeller = true,
            isFeaturedOffer = true,
            badgeAr = "خصم 20%",
            variants = listOf("256 جيجا • أسود تيتانيوم", "512 جيجا • أزرق سماوي"),
            specs = listOf(
                "الشاشة" to "6.7 بوصة OLED تردد 120Hz",
                "التخزين والرام" to "256 جيجابايت + 12 جيجابايت RAM",
                "الكاميرا" to "ثلاثية 108 ميجابكسل OIS",
                "البطارية" to "5000mAh شحن سريع 67W"
            ),
            imageRes = R.drawable.img_prod_smartphone
        ),
        Product(
            id = "watch_royal_chrono",
            nameAr = "ساعة جياش الكلاسيكية كرونوغراف",
            subtitleAr = "حركة أوتوماتيكية دقيقة • تصميم عصري أنيق",
            descriptionAr = "تحفة أنيقة تجمع بين الدقة المتناهية والإطار المصقول مع لمسة عقارب دقيقة، مزودة بزجاج ياقوتي مقاوم للخدش وسوار جلد طبيعي يمنحك حضوراً راقياً في كل مناسبة.",
            category = ProductCategory.WATCHES,
            priceSar = 3450.0,
            originalPriceSar = 4200.0,
            rating = 4.9,
            reviewCount = 148,
            isBestSeller = true,
            isFeaturedOffer = true,
            badgeAr = "الأكثر مبيعاً",
            variants = listOf("٤٢ مم • كلاسيك", "٤٠ مم • فضي وأسود"),
            specs = listOf(
                "نوع الحركة" to "أوتوماتيك دقيق عيار J-88",
                "الزجاج" to "كريستال ياقوتي مضاد للانعكاس",
                "مقاومة الماء" to "١٠٠ متر (10 ATM)",
                "الضمان" to "ضمان شامل ٥ سنوات من JASH.COM"
            ),
            imageRes = R.drawable.img_prod_watch
        ),
        Product(
            id = "perfume_oud_imperial",
            nameAr = "عطر جياش عود وعنبر الأصالة",
            subtitleAr = "عود معتّق • نفحات الهيل والزعفران",
            descriptionAr = "تركيز عطري فاخر بروح عربية أصيلة، يفتتح بنفحات الهيل والزعفران، ليستقر على قلب من العود المعتّق والعنبر الدافئ بثبات يدوم طوال اليوم.",
            category = ProductCategory.PERFUMES,
            priceSar = 890.0,
            originalPriceSar = 1150.0,
            rating = 4.95,
            reviewCount = 264,
            isBestSeller = true,
            isFeaturedOffer = true,
            badgeAr = "عرض حصري",
            variants = listOf("١٠٠ مل • إكستريت دي بارفان", "٢٠٠ مل • إصدار الضيافة"),
            specs = listOf(
                "التركيز" to "Extrait de Parfum 35%",
                "المقدمة" to "زعفران، هيل يمني، برغموت",
                "القاعدة" to "عود معتّق، عنبر دافئ، خشب الصندل",
                "التغليف" to "زجاج مصقول بغطاء فاخر"
            ),
            imageRes = R.drawable.img_prod_perfume
        ),
        Product(
            id = "bag_couture_noir",
            nameAr = "حقيبة جياش الجلدية الفاخرة",
            subtitleAr = "جلد طبيعي فاخر • تصميم عملي أنيق",
            descriptionAr = "تصميم هندسي عصري مصنوع يدوياً من أفخر الجلود الطبيعية بتطريز ماسي دقيق وقفل معدني أنيق وتقسيم داخلي عملي يناسب يومك.",
            category = ProductCategory.BAGS,
            priceSar = 2790.0,
            originalPriceSar = null,
            rating = 4.85,
            reviewCount = 97,
            isBestSeller = true,
            isFeaturedOffer = false,
            badgeAr = "إصدار خاص",
            variants = listOf("حجم متوسط • كلاسيك", "حجم ميني • أسود"),
            specs = listOf(
                "الخامة" to "جلد طبيعي ١٠٠٪ عالي الجودة",
                "البطانة" to "قماش ناعم متين",
                "الإغلاق" to "قفل معدني متين وأنيق",
                "الملحقات" to "حقيبة حفظ قماشية وشهادة أصالة"
            ),
            imageRes = R.drawable.img_prod_bag
        ),
        Product(
            id = "jewelry_gold_cuff",
            nameAr = "طقم الياقوت وسوار جياش",
            subtitleAr = "سوار فضي منحوت وخاتم ياقوت طبيعي",
            descriptionAr = "قطعتان متناغمتان بتصميم يمني معاصر يجمع بين لمعان المعدن المصقول وفخامة حجر الياقوت الطبيعي لإطلالة رسمية ويومية متفردة.",
            category = ProductCategory.JEWELRY,
            priceSar = 1950.0,
            originalPriceSar = 2400.0,
            rating = 4.9,
            reviewCount = 112,
            isBestSeller = false,
            isFeaturedOffer = true,
            badgeAr = "خصم 19%",
            variants = listOf("مقاس متوسط M", "مقاس كبير L"),
            specs = listOf(
                "المعدن" to "سبائك فضية مصقولة مضادة للأكسدة",
                "الأحجار" to "ياقوت طبيعي مقصوص يدوياً",
                "الحساسية" to "خالٍ من النيكل ومناسب للبشرة الحساسة",
                "التقديم" to "علبة مجوهرات JASH.COM الفاخرة"
            ),
            imageRes = R.drawable.img_prod_jewelry
        ),
        Product(
            id = "acc_titanium_aviator",
            nameAr = "نظارة جياش العصرية بإطار خفيف",
            subtitleAr = "إطار تيتانيوم • عدسات مستقطبة UV400",
            descriptionAr = "نظارة شمسية فائقة الخفة بإطار أنيق وعدسات مستقطبة مقاومة للأشعة فوق البنفسجية مصممة لراحة قصوى تحت أشعة الشمس.",
            category = ProductCategory.ACCESSORIES,
            priceSar = 1180.0,
            originalPriceSar = null,
            rating = 4.8,
            reviewCount = 83,
            isBestSeller = true,
            isFeaturedOffer = false,
            badgeAr = "الأكثر طلباً",
            variants = listOf("عدسة متدرجة • إطار أسود", "عدسة داكنة • إطار فضي"),
            specs = listOf(
                "الإطار" to "خليط تيتانيوم خفيف الوزن",
                "العدسات" to "مستقطبة حماية UV400 كاملة",
                "الوزن" to "٢١ جرام فقط",
                "الملحقات" to "حافظة جلدية ومنديل تنظيف"
            ),
            imageRes = R.drawable.img_prod_sunglasses
        ),
        Product(
            id = "acc_vip_gift_trunk",
            nameAr = "صندوق هدايا متجر جياش المتكامل",
            subtitleAr = "باقة الإهداء الفاخرة • تغليف ملكي أنيق",
            descriptionAr = "تجربة إهداء متكاملة من JASH.COM داخل صندوق عرض أنيق يضم عطراً مركزاً وإكسسوارات مختارة مع بطاقة إهداء مخصصة.",
            category = ProductCategory.PERFUMES,
            priceSar = 2250.0,
            originalPriceSar = 2850.0,
            rating = 4.95,
            reviewCount = 76,
            isBestSeller = false,
            isFeaturedOffer = true,
            badgeAr = "توفير ٦٠٠ ر.س",
            variants = listOf("باقة رجالية أنيقة", "باقة نسائية راقية"),
            specs = listOf(
                "المحتويات" to "عطر ١٠٠ مل + بخور عود + قلم أنيق",
                "التغليف" to "صندوق فاخر بشريط حريري أنيق",
                "الشحن" to "شحن سريع ومجاني لجميع المناطق",
                "الإهداء" to "إمكانية كتابة رسالة إهداء مجانية"
            ),
            imageRes = R.drawable.img_prod_giftbox
        ),
        Product(
            id = "acc_executive_pen",
            nameAr = "قلم جياش التنفيذي الأنيق",
            subtitleAr = "جسم معدني مصقول • كتابة سلسة فاخرة",
            descriptionAr = "قلم توقيع أنيق بتوازن هندسي مثالي في اليد، هيكل مطلي بدقة مع تفاصيل مصقولة تعكس الذوق الرفيع في اجتماعاتك.",
            category = ProductCategory.ACCESSORIES,
            priceSar = 940.0,
            originalPriceSar = null,
            rating = 4.75,
            reviewCount = 54,
            isBestSeller = false,
            isFeaturedOffer = false,
            badgeAr = "وصل حديثاً",
            variants = listOf("رأس حبر جاف", "ريشة حبر سائل"),
            specs = listOf(
                "الهيكل" to "معدن متين مطلي عالي الجودة",
                "الريشة" to "فولاذ مصقول محفور بشعار JASH",
                "العلبة" to "علبة عرض مكتبية أنيقة",
                "العبوات" to "يشمل عبوتين إضافيتين"
            ),
            imageRes = R.drawable.img_prod_pen
        ),
        Product(
            id = "acc_silk_cashmere_scarf",
            nameAr = "شال جياش التراثي منسوج يدوياً",
            subtitleAr = "خيوط كشمير وقطن ناعم • حياكة ثنائية",
            descriptionAr = "مزيج استثنائي من القطن الطبيعي والكشمير الناعم بألوان متناسقة وتطريز دقيق ليمنحك دفئاً وأناقة أصيلة.",
            category = ProductCategory.BAGS,
            priceSar = 720.0,
            originalPriceSar = 920.0,
            rating = 4.85,
            reviewCount = 69,
            isBestSeller = false,
            isFeaturedOffer = true,
            badgeAr = "عرض الموسم",
            variants = listOf("٢٠٠ × ٧٠ سم • إصدار خاص"),
            specs = listOf(
                "الخامة" to "٧٠٪ كشمير ناعم + ٣٠٪ قطن طبيعي",
                "الحياكة" to "نسيج ثنائي الوجه بتفاصيل متقنة",
                "العناية" to "غسيل لطيف أو تنظيف جاف",
                "الطابع" to "مستوحى من هوية JASH.COM"
            ),
            imageRes = R.drawable.img_prod_scarf
        )
    )

    fun findById(id: String): Product? = products.firstOrNull { it.id == id }
}
