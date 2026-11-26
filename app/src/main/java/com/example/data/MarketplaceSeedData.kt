package com.example.data

import com.example.R
import com.example.model.AdCurrency
import com.example.model.AdListing
import com.example.model.MarketplaceCategory
import com.example.model.NotificationDoc
import com.example.model.StoreProfile
import com.google.firebase.Timestamp

object MarketplaceSeedData {

    val sampleStores: List<StoreProfile> = listOf(
        StoreProfile(
            id = "store_jash_official",
            ownerId = "seed_jash_official",
            ownerName = "إدارة متجر جياش",
            name = "متجر جياش الرسمي JASH.COM",
            tagline = "كل ما تحتاجه في مكان واحد",
            description = "المتجر الرسمي لمنصة جياش — تشكيلة مختارة من الساعات، العطور، الحقائب الجلدية، المجوهرات والإكسسوارات بجودة مضمونة وتوصيل سريع لجميع المحافظات.",
            categoryId = MarketplaceCategory.GENERAL.id,
            governorate = "حضرموت",
            city = "المكلا",
            phone = "777000100",
            verified = true,
            status = "ACTIVE",
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_giftbox
        ),
        StoreProfile(
            id = "store_hadhramaut_motors",
            ownerId = "seed_motors",
            ownerName = "سالم بن محفوظ",
            name = "معرض حضرموت للسيارات",
            tagline = "سيارات مفحوصة ومضمونة في المكلا وسيئون",
            description = "بيع وشراء واستبدال سيارات الدفع الرباعي والسيدان الحديثة مع فحص شامل وضمان الأوراق الجمركية.",
            categoryId = MarketplaceCategory.CARS.id,
            governorate = "حضرموت",
            city = "المكلا",
            phone = "771234567",
            verified = true,
            status = "ACTIVE",
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_car_suv_1795289693178
        ),
        StoreProfile(
            id = "store_yemen_tech",
            ownerId = "seed_tech",
            ownerName = "عمار باعشن",
            name = "عالم التقنية والهواتف",
            tagline = "أحدث الهواتف الذكية والأجهزة الإلكترونية",
            description = "تشكيلة متجددة من الهواتف الحديثة، الحواسيب المحمولة، الشاشات، وملحقات الطاقة الشمسية والبطاريات.",
            categoryId = MarketplaceCategory.PHONES.id,
            governorate = "صنعاء",
            city = "أمانة العاصمة",
            phone = "735009988",
            verified = true,
            status = "ACTIVE",
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_sunglasses
        ),
        StoreProfile(
            id = "store_alabrar_realestate",
            ownerId = "seed_realestate",
            ownerName = "عبدالله الكثيري",
            name = "مكتب الأصالة للعقارات والأراضي",
            tagline = "فرص سكنية واستثمارية موثقة",
            description = "تسويق الأراضي السكنية والتجارية والشقق والفلل في حضرموت وعدن وصنعاء بإجراءات قانونية موثقة.",
            categoryId = MarketplaceCategory.REAL_ESTATE.id,
            governorate = "حضرموت",
            city = "سيئون",
            phone = "712345678",
            verified = false,
            status = "ACTIVE",
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_villa_estate_1795289692816
        )
    )

    val sampleAds: List<AdListing> = listOf(
        AdListing(
            id = "ad_car_hilux_2023",
            userId = "seed_motors",
            ownerName = "معرض حضرموت للسيارات",
            title = "تويوتا هايلوكس دبل 2023 جمرك المكلا نظيفة",
            description = "سيارة تويوتا هايلوكس غمارتين دبل 4x4 موديل 2023، محرك بنزين 2700 سي سي، عداد 28 ألف كم فقط، بودي وكالة خالٍ من الحوادث، مكيف بارد جداً، أوراق جمركية جاهزة في المكلا.",
            categoryId = MarketplaceCategory.CARS.id,
            price = 94000.0,
            currency = AdCurrency.SAR.code,
            governorate = "حضرموت",
            city = "المكلا",
            contactPhone = "771234567",
            storeId = "store_hadhramaut_motors",
            storeName = "معرض حضرموت للسيارات",
            featured = true,
            status = "ACTIVE",
            viewsCount = 342L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_car_suv_1795289693178
        ),
        AdListing(
            id = "ad_estate_villa_mukalla",
            userId = "seed_realestate",
            ownerName = "مكتب الأصالة للعقارات",
            title = "فيلا سكنية دورين بتشطيب حديث في فوة - المكلا",
            description = "فيلا مستقلة مساحة 400 متر مربع على شارعين 14 متر، تشطيب سوبر ديلوكس، 5 غرف نوم ومجلس رجال واسع وحوش يتسع لسيارتين مع خزان أرضي ومنظومة طاقة شمسية متكاملة.",
            categoryId = MarketplaceCategory.REAL_ESTATE.id,
            price = 185000.0,
            currency = AdCurrency.USD.code,
            governorate = "حضرموت",
            city = "المكلا",
            contactPhone = "712345678",
            storeId = "store_alabrar_realestate",
            storeName = "مكتب الأصالة للعقارات والأراضي",
            featured = true,
            status = "ACTIVE",
            viewsCount = 518L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_villa_estate_1795289692816
        ),
        AdListing(
            id = "ad_phone_s24_ultra",
            userId = "seed_tech",
            ownerName = "عالم التقنية والهواتف",
            title = "سامسونج جالكسي S24 الترا 512 جيجا شبه جديد",
            description = "هاتف Samsung Galaxy S24 Ultra ذاكرة 512 جيجا ورام 12 جيجا، استخدام نظيف جداً مع الكرتون الأصلي والشاحن، بطارية ممتازة، يدعم شريحتين وeSIM.",
            categoryId = MarketplaceCategory.PHONES.id,
            price = 3200.0,
            currency = AdCurrency.SAR.code,
            governorate = "صنعاء",
            city = "أمانة العاصمة",
            contactPhone = "735009988",
            storeId = "store_yemen_tech",
            storeName = "عالم التقنية والهواتف",
            featured = true,
            status = "ACTIVE",
            viewsCount = 289L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_pen
        ),
        AdListing(
            id = "ad_elec_solar_system",
            userId = "seed_tech",
            ownerName = "عالم التقنية والهواتف",
            title = "منظومة طاقة شمسية 5 كيلو واط + بطارية ليثيوم",
            description = "منظومة متكاملة تشمل انفرتر هجين 5KW وبطارية ليثيوم 200 أمبير و6 ألواح طاقة شمسية أحادية البلورة مع ضمان سنتين وخدمة التركيب في عدن وحضرموت.",
            categoryId = MarketplaceCategory.ELECTRONICS.id,
            price = 2850.0,
            currency = AdCurrency.USD.code,
            governorate = "عدن",
            city = "المنصورة",
            contactPhone = "735009988",
            storeId = "store_yemen_tech",
            storeName = "عالم التقنية والهواتف",
            featured = false,
            status = "ACTIVE",
            viewsCount = 196L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_sunglasses
        ),
        AdListing(
            id = "ad_furniture_majlis",
            userId = "seed_furniture",
            ownerName = "مفروشات السدرة",
            title = "طقم مجلس عربي فاخر خشب زان وتنجيد أزرق ملكي وأسود",
            description = "مجلس عربي يتسع لـ 12 شخصاً، خشب زان أصلي متين مع قماش مخملي مقاوم للبقع وطاولة وسط من الخشب الطبيعي.",
            categoryId = MarketplaceCategory.FURNITURE.id,
            price = 420000.0,
            currency = AdCurrency.YER.code,
            governorate = "حضرموت",
            city = "سيئون",
            contactPhone = "774455667",
            featured = false,
            status = "ACTIVE",
            viewsCount = 134L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_bag
        ),
        AdListing(
            id = "ad_job_accountant",
            userId = "seed_hr",
            ownerName = "شركة النخبة التجارية",
            title = "مطلوب محاسب مالي بدوام كامل - المكلا",
            description = "تعلن شركة النخبة عن حاجتها لمحاسب مالي خبرة سنتين على الأقل في الأنظمة المحاسبية وإعداد التقارير الشهرية. راتب مجزٍ وحوافز شهرية.",
            categoryId = MarketplaceCategory.JOBS.id,
            price = 250000.0,
            currency = AdCurrency.YER.code,
            governorate = "حضرموت",
            city = "المكلا",
            contactPhone = "778899001",
            featured = false,
            status = "ACTIVE",
            viewsCount = 410L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_pen
        ),
        AdListing(
            id = "ad_service_shipping",
            userId = "seed_services",
            ownerName = "النقل السريع اليمني",
            title = "خدمات نقل وتوصيل البضائع بين المحافظات يومياً",
            description = "نقل آمن وسريع للطرود والبضائع التجارية بين حضرموت وعدن وصنعاء وتعز مع تتبع مستمر وأسعار مناسبة للتجار.",
            categoryId = MarketplaceCategory.SERVICES.id,
            price = 0.0,
            currency = AdCurrency.YER.code,
            governorate = "تعز",
            city = "المدينة",
            contactPhone = "770112233",
            featured = false,
            status = "ACTIVE",
            viewsCount = 167L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_scarf
        ),
        AdListing(
            id = "ad_general_jash_perfume",
            userId = "seed_jash_official",
            ownerName = "متجر جياش الرسمي JASH.COM",
            title = "عطر جياش عود وعنبر الأصالة + باقة إهداء",
            description = "تركيز عطري أصيل بنفحات الهيل والعود والعنبر الدافئ من متجر جياش الرسمي، متوفر للشحن المباشر أو الطلب عبر السلة.",
            categoryId = MarketplaceCategory.GENERAL.id,
            price = 890.0,
            currency = AdCurrency.SAR.code,
            governorate = "حضرموت",
            city = "المكلا",
            contactPhone = "777000100",
            storeId = "store_jash_official",
            storeName = "متجر جياش الرسمي JASH.COM",
            featured = true,
            status = "ACTIVE",
            viewsCount = 625L,
            createdAt = Timestamp.now(),
            localDrawableRes = R.drawable.img_prod_perfume
        )
    )

    val sampleNotifications: List<NotificationDoc> = listOf(
        NotificationDoc(
            id = "notif_welcome",
            title = "مرحباً بك في منصة JASH.COM – جياش",
            body = "استكشف الإعلانات والمتاجر الموثقة أو أضف إعلانك الأول مجاناً الآن.",
            type = "WELCOME",
            read = false,
            createdAt = Timestamp.now()
        ),
        NotificationDoc(
            id = "notif_promo",
            title = "عرض متجر جياش الرسمي",
            body = "استخدم الكود JASH10 في السلة للحصول على خصم ١٠٪ على منتجات متجر جياش.",
            type = "OFFER",
            read = false,
            createdAt = Timestamp.now()
        )
    )
}
