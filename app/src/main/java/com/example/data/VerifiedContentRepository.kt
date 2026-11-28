package com.example.data

object VerifiedContentRepository {

    val awarenessStats: List<AwarenessStat> = listOf(
        AwarenessStat(
            id = "stat_8_lives",
            figure = "Up to 8",
            label = "Lives Saved",
            detail = "One deceased organ donor can save up to 8 lives through vital organ transplants.",
            source = "HRSA / OrganDonor.gov"
        ),
        AwarenessStat(
            id = "stat_75_lives",
            figure = "75+",
            label = "Lives Enhanced",
            detail = "A single donor can heal or improve more than 75 lives through cornea and tissue donation.",
            source = "HRSA / OrganDonor.gov"
        ),
        AwarenessStat(
            id = "stat_waiting",
            figure = "100,000+",
            label = "People Waiting",
            detail = "Over 100,000 men, women, and children are on the U.S. national transplant waiting list.",
            source = "OPTN / HRSA"
        )
    )

    val organs: List<OrganInfo> = listOf(
        OrganInfo(
            id = "heart",
            name = "Heart",
            subtitle = "Circulatory System • Vital Organ",
            donationType = OrganDonationType.DECEASED_ONLY,
            summary = "Pumps oxygen-rich blood throughout the body. Donated hearts help people living with severe, end-stage heart failure.",
            whatItDoes = "The heart is a muscular organ that circulates blood, oxygen, and nutrients to every cell in the body. When disease or congenital defects permanently weaken the heart muscle, standard treatments may no longer be enough.",
            howDonationWorks = "Heart donation occurs only after death (deceased donation), typically when a donor is declared brain dead in a hospital setting. Specialists carefully match donor and recipient blood type, body size, and medical urgency. Because heart tissue is highly sensitive, recovery and transport happen rapidly under strict medical preservation.",
            whoBenefits = "Adults and children with severe cardiomyopathy, advanced coronary artery disease, or complex congenital heart defects who have exhausted medical and surgical alternatives.",
            keyFacts = listOf(
                "A donated heart can give someone with end-stage heart failure a renewed chance at life.",
                "Heart valves can also be donated separately as tissue to repair damaged valves in other patients.",
                "Medical teams evaluate heart function closely at the time of donation to ensure recipient safety."
            ),
            sourceCitation = "Source: HRSA OrganDonor.gov & OPTN Educational Guidelines"
        ),
        OrganInfo(
            id = "kidney",
            name = "Kidney",
            subtitle = "Renal System • Most Needed Organ",
            donationType = OrganDonationType.LIVING_AND_DECEASED,
            summary = "Filters waste and excess fluid from blood. Most people are born with two kidneys and can live a healthy life with one.",
            whatItDoes = "Kidneys filter waste products, balance electrolytes, regulate blood pressure, and help produce red blood cells. When both kidneys fail, patients require ongoing dialysis or a kidney transplant.",
            howDonationWorks = "Kidneys can be donated either after death or by a healthy living donor. Living donation is possible because a single healthy kidney can perform the work of two. Living donors undergo thorough independent medical and psychological evaluations at an authorized transplant center before being approved.",
            whoBenefits = "People with end-stage kidney disease caused by conditions such as diabetes, uncontrolled hypertension, polycystic kidney disease, or autoimmune disorders.",
            keyFacts = listOf(
                "Kidneys are the most commonly needed organ on transplant waiting lists worldwide.",
                "One deceased donor can donate both kidneys, potentially helping two separate recipients.",
                "Living donor kidneys often begin functioning quickly and have strong long-term outcomes."
            ),
            sourceCitation = "Source: HRSA OrganDonor.gov & National Kidney Educational Resources"
        ),
        OrganInfo(
            id = "liver",
            name = "Liver",
            subtitle = "Metabolic System • Regenerative Organ",
            donationType = OrganDonationType.LIVING_AND_DECEASED,
            summary = "Processes nutrients, filters toxins, and produces essential proteins. Uniquely capable of regenerating healthy tissue.",
            whatItDoes = "The liver performs hundreds of vital tasks, including filtering toxins from blood, aiding digestion, storing energy, and making proteins needed for blood clotting.",
            howDonationWorks = "A liver can be donated after death or in part by a living donor. Because liver tissue naturally regenerates, a surgeon can transplant a portion of a healthy living donor's liver; both the donor's remaining liver and the recipient's transplanted portion grow back to full working size over several weeks.",
            whoBenefits = "Patients experiencing acute liver failure, chronic cirrhosis, metabolic liver diseases, or certain congenital biliary conditions in children.",
            keyFacts = listOf(
                "In some cases, a single deceased donor liver can be split to save both an adult and a child.",
                "The liver is the only major internal organ capable of significant natural regeneration.",
                "Matching considers blood type, body size, and severity of liver illness."
            ),
            sourceCitation = "Source: HRSA OrganDonor.gov & OPTN"
        ),
        OrganInfo(
            id = "lungs",
            name = "Lungs",
            subtitle = "Respiratory System • Single or Double",
            donationType = OrganDonationType.DECEASED_ONLY,
            summary = "Deliver oxygen into the bloodstream and remove carbon dioxide. One donor can help one or two people breathe again.",
            whatItDoes = "The lungs exchange oxygen from the air into the bloodstream while releasing carbon dioxide. Severe chronic lung diseases can make even simple daily activities exhausting without supplemental oxygen.",
            howDonationWorks = "Lung donation primarily occurs through deceased donation. Depending on the medical condition of the recipients, a donor's two lungs may be transplanted together into one person (double-lung transplant) or separated so each lung helps a different person (single-lung transplant).",
            whoBenefits = "Individuals with advanced pulmonary fibrosis, cystic fibrosis, severe COPD, or pulmonary hypertension who meet clinical transplant evaluation criteria.",
            keyFacts = listOf(
                "Donor lungs are carefully assessed for size compatibility, oxygenation capacity, and overall tissue health.",
                "One donor may restore breathing to up to two people through single-lung transplants.",
                "Advances in preservation technology help clinical teams assess and protect donated lungs during transport."
            ),
            sourceCitation = "Source: HRSA OrganDonor.gov & OPTN"
        ),
        OrganInfo(
            id = "eyes_cornea",
            name = "Eyes / Cornea",
            subtitle = "Vision Restoration • Tissue Donation",
            donationType = OrganDonationType.TISSUE_CORNEA,
            summary = "The cornea is the clear front dome of the eye. Cornea donation restores sight to people affected by corneal blindness.",
            whatItDoes = "The cornea focuses light entering the eye so you can see clearly. Injury, infection, or inherited conditions can cloud or scar the cornea, causing severe vision loss or blindness.",
            howDonationWorks = "Eye and cornea donation takes place after death, usually within several hours. Unlike solid organs, cornea donation does not require blood-type matching or life support at the time of death, meaning far more people are eligible to donate their corneas—even many individuals who wore glasses or had cataracts.",
            whoBenefits = "People of all ages living with keratoconus, corneal scarring from injury or infection, or inherited corneal dystrophies.",
            keyFacts = listOf(
                "Cornea donation restores sight and can help two recipients from a single donor.",
                "Whole eyes are not transplanted; only the clear corneal tissue or sclera is used to restore vision or repair eye structure.",
                "Cornea donation does not affect the appearance of the donor for funeral or viewing services."
            ),
            sourceCitation = "Source: HRSA OrganDonor.gov & Eye Bank Awareness Guidelines"
        )
    )

    val verifiedTransplantCenters: List<TransplantCenter> = listOf(
        TransplantCenter(
            id = "mayo_clinic",
            name = "Mayo Clinic Transplant Center",
            city = "Rochester, MN (also Phoenix, AZ & Jacksonville, FL)",
            region = "Minnesota / Arizona / Florida",
            country = "United States",
            phoneDisplay = "866-227-1569 (MN) • 800-344-6296 (AZ) • 904-956-3309 (FL)",
            phoneDial = "8662271569",
            websiteUrl = "https://www.mayoclinic.org/departments-centers/transplant-center",
            programs = listOf("Heart", "Kidney", "Liver", "Lungs", "Cornea"),
            verificationNote = "Verified public transplant center directory listing (Mayo Clinic official portal).",
            overview = "A multidisciplinary academic transplant center offering adult and pediatric solid-organ and living-donor transplant care across three primary U.S. campuses."
        ),
        TransplantCenter(
            id = "cleveland_clinic",
            name = "Cleveland Clinic Transplant Center",
            city = "Cleveland, OH",
            region = "Ohio",
            country = "United States",
            phoneDisplay = "216-444-2394 (General) • 866-320-4573 (Appointments)",
            phoneDial = "2164442394",
            websiteUrl = "https://my.clevelandclinic.org/departments/transplant",
            programs = listOf("Heart", "Kidney", "Liver", "Lungs", "Cornea"),
            verificationNote = "Verified public transplant center directory listing (Cleveland Clinic official portal).",
            overview = "Provides comprehensive adult and pediatric solid-organ transplant evaluation, surgical care, living-donor programs, and post-transplant follow-up."
        ),
        TransplantCenter(
            id = "johns_hopkins",
            name = "Johns Hopkins Comprehensive Transplant Center",
            city = "Baltimore, MD",
            region = "Maryland",
            country = "United States",
            phoneDisplay = "410-614-5700 (Appointments)",
            phoneDial = "4106145700",
            websiteUrl = "https://www.hopkinsmedicine.org/transplant",
            programs = listOf("Heart", "Kidney", "Liver", "Lungs", "Cornea"),
            verificationNote = "Verified public transplant center directory listing (Johns Hopkins Medicine official portal).",
            overview = "Academic medical center known for multi-organ transplantation, living-donor kidney and liver programs, and transplant immunology research."
        ),
        TransplantCenter(
            id = "mass_general",
            name = "Massachusetts General Transplant Center",
            city = "Boston, MA",
            region = "Massachusetts",
            country = "United States",
            phoneDisplay = "617-643-4533 (General) • 877-644-2860 (Abdominal Intake)",
            phoneDial = "6176434533",
            websiteUrl = "https://www.massgeneral.org/transplant",
            programs = listOf("Heart", "Kidney", "Liver", "Lungs"),
            verificationNote = "Verified public transplant center directory listing (Massachusetts General Hospital official portal).",
            overview = "Established academic transplant center offering coordinated evaluation, surgical teams, and long-term patient support for heart, lung, liver, and kidney recipients."
        ),
        TransplantCenter(
            id = "ucla_health",
            name = "UCLA Health Transplant Services",
            city = "Los Angeles, CA",
            region = "California",
            country = "United States",
            phoneDisplay = "310-825-9111 (Medical Center) • 310-825-6836 (Kidney)",
            phoneDial = "3108259111",
            websiteUrl = "https://www.uclahealth.org/medical-services/transplants",
            programs = listOf("Heart", "Kidney", "Liver", "Lungs", "Cornea"),
            verificationNote = "Verified public transplant center directory listing (UCLA Health official portal).",
            overview = "Provides adult and pediatric organ transplantation services, living-donor evaluation, and specialized post-transplant care in Southern California."
        ),
        TransplantCenter(
            id = "stanford_health",
            name = "Stanford Health Care Transplant Center",
            city = "Palo Alto, CA",
            region = "California",
            country = "United States",
            phoneDisplay = "650-498-6000 • 866-742-4811 (Referring Providers)",
            phoneDial = "6504986000",
            websiteUrl = "https://stanfordhealthcare.org",
            programs = listOf("Heart", "Kidney", "Liver", "Lungs"),
            verificationNote = "Verified public transplant center directory listing (Stanford Health Care official portal).",
            overview = "Academic health system providing multidisciplinary solid-organ transplant evaluation, clinical coordination, and patient education in Northern California."
        )
    )

    val officialRegistries: List<OfficialRegistry> = listOf(
        OfficialRegistry(
            id = "reg_organdonor_gov",
            name = "OrganDonor.gov (HRSA)",
            countryRegion = "United States",
            description = "Official U.S. government portal for organ, eye, and tissue donation education and links to state donor registries.",
            websiteUrl = "https://www.organdonor.gov"
        ),
        OfficialRegistry(
            id = "reg_optn_directory",
            name = "OPTN Transplant Center Directory",
            countryRegion = "United States",
            description = "Official Organ Procurement and Transplantation Network member directory to verify authorized U.S. transplant hospitals.",
            websiteUrl = "https://optn.transplant.hrsa.gov/members/directory/"
        ),
        OfficialRegistry(
            id = "reg_notto_india",
            name = "NOTTO – National Organ & Tissue Transplant Organisation",
            countryRegion = "India",
            description = "Official Ministry of Health & Family Welfare (Government of India) national registry, pledge portal, and 24x7 awareness helpline.",
            websiteUrl = "https://notto.mohfw.gov.in",
            helplineDisplay = "1800-11-4770 (24x7 Toll-Free)",
            helplineDial = "1800114770"
        ),
        OfficialRegistry(
            id = "reg_nhs_uk",
            name = "NHS Organ Donation",
            countryRegion = "United Kingdom",
            description = "Official NHS Blood and Transplant resource for recording donation decisions and reading verified guidance in the UK.",
            websiteUrl = "https://www.organdonation.nhs.uk"
        )
    )

    val availableRegions = listOf("United States", "India", "United Kingdom", "Global")
}
