package com.example.data

data class AwarenessNewsItem(
    val id: String,
    val title: String,
    val category: String,
    val impactBadge: String,
    val dateLabel: String,
    val region: String,
    val summary: String,
    val fullStoryParagraphs: List<String>,
    val keyTakeaway: String,
    val sourceName: String,
    val sourceUrl: String
)

object AwarenessNewsRepository {

    val newsCategories = listOf("All", "Lives Saved", "Global Milestones", "Community Campaigns")

    val newsItems: List<AwarenessNewsItem> = listOf(
        AwarenessNewsItem(
            id = "news_unos_2025",
            title = "U.S. Reaches Fifth Consecutive Record Year With 49,064 Life-Saving Transplants",
            category = "Global Milestones",
            impactBadge = "49,064 Transplants",
            dateLabel = "2025 National Milestone",
            region = "United States",
            summary = "Official UNOS and OPTN reports highlight 49,064 organ transplants in 2025—driven by growing living donations and system-wide advancements.",
            fullStoryParagraphs = listOf(
                "According to official data released by the United Network for Organ Sharing (UNOS) and the Organ Procurement and Transplantation Network (OPTN), the United States set an all-time annual record for the fifth consecutive year with 49,064 organ transplants in 2025, building on 48,149 procedures in 2024.",
                "Living donations rose by 3% to 7,237 living donors in 2025, while liver transplants climbed to a record 12,344 procedures—including a 17% increase in living-donor liver transplants. These milestones show how clinical collaboration and donor generosity directly translate into second chances at life.",
                "At the same time, UNOS noted a slight dip in deceased donations compared to the prior year, underscoring why ongoing public awareness, official state donor registration, and open family conversations remain vital for the more than 100,000 patients still waiting."
            ),
            keyTakeaway = "Record transplant numbers prove awareness works—yet sharing your wishes with loved ones remains essential so every willing donor's gift can be honored.",
            sourceName = "UNOS / OPTN (HRSA)",
            sourceUrl = "https://unos.org"
        ),
        AwarenessNewsItem(
            id = "news_nhs_josh",
            title = "How One Young Man's Registered Decision Saved Six Lives",
            category = "Lives Saved",
            impactBadge = "6 Lives Saved",
            dateLabel = "NHS Awareness Feature",
            region = "United Kingdom",
            summary = "When 24-year-old Josh suffered a tragic accident, his prior decision on the NHS Organ Donor Register empowered his family to save six lives.",
            fullStoryParagraphs = listOf(
                "Highlighted by NHS Blood and Transplant during national Organ Donation Week, Lisa Chapman shared the story of her 24-year-old son, Josh, who suffered a fatal brain injury following a road accident.",
                "Because Josh had already recorded his decision on the NHS Organ Donor Register when renewing his driving licence, his family knew his wishes with certainty during an unimaginable moment. Honoring Josh's choice enabled his donated organs to save the lives of six people.",
                "Donor families frequently emphasize that knowing their loved one's decision beforehand brings comfort and pride, turning grief into a lasting legacy of life."
            ),
            keyTakeaway = "Recording your wish on an official registry and telling your family gives loved ones clarity when it matters most.",
            sourceName = "NHS Blood and Transplant",
            sourceUrl = "https://www.organdonation.nhs.uk"
        ),
        AwarenessNewsItem(
            id = "news_notto_india_500k",
            title = "India Crosses 500,000+ Official Organ Donation Pledges Through Nationwide Drives",
            category = "Community Campaigns",
            impactBadge = "500K+ Pledges",
            dateLabel = "NOTTO National Update",
            region = "India",
            summary = "Driven by 'Angdaan Mahotsav' and 'Jug Jug Jiyo Abhiyaan' campaigns, NOTTO reports over half a million citizens pledging organs digitally.",
            fullStoryParagraphs = listOf(
                "Under the Ministry of Health and Family Welfare, India's National Organ and Tissue Transplant Organisation (NOTTO) launched sustained community outreach programs—including Angdaan Mahotsav and the year-long Jug Jug Jiyo Abhiyaan campaign—reaching schools, colleges, public fairs, and rural Panchayati Raj networks.",
                "Through simplified digital pledging linked with national health IDs, India crossed a landmark milestone of more than 5 lakh (500,000) formal organ donation pledges alongside a multi-fold growth in total annual organ transplants over the past decade.",
                "During Indian Organ Donation Day, donor families who said yes to life in moments of profound grief are honored nationwide alongside transplant recipients and medical teams."
            ),
            keyTakeaway = "Community-level education in schools, neighborhoods, and families clears myths about brain-stem death and inspires hundreds of thousands to pledge.",
            sourceName = "NOTTO / Ministry of Health (India)",
            sourceUrl = "https://notto.mohfw.gov.in"
        ),
        AwarenessNewsItem(
            id = "news_nhs_ollie_miriam",
            title = "A Decade of Life: How One Teen's Gift Saved an 11-Month-Old Baby",
            category = "Lives Saved",
            impactBadge = "10+ Years of Life",
            dateLabel = "Family Legacy Story",
            region = "United Kingdom",
            summary = "Ten years after receiving a life-saving liver transplant from 17-year-old donor Miriam Lee, Ollie Jolliff and both families advocate together for awareness.",
            fullStoryParagraphs = listOf(
                "Featured in NHS Organ Donation awareness coverage, baby Ollie Jolliff was just 11 months old when he urgently needed a liver transplant to survive.",
                "His life was saved through the generosity of 17-year-old Miriam Lee, whose parents honored her registered wish to be an organ donor after her passing. A decade later, Ollie is thriving—and both the Jolliff and Lee families reunite annually to champion organ donation awareness.",
                "Their shared bond illustrates how a single decision can ripple forward for decades, giving children the chance to grow up, attend school, and build full lives."
            ),
            keyTakeaway = "Organ donation does not just save a moment—it gives recipients decades of birthdays, milestones, and memories with their families.",
            sourceName = "NHS Organ Donation UK",
            sourceUrl = "https://www.organdonation.nhs.uk"
        ),
        AwarenessNewsItem(
            id = "news_nhs_100k_milestone",
            title = "30 Years of Hope: Over 100,000 Lives Saved Through the UK Organ Donor Register",
            category = "Global Milestones",
            impactBadge = "100,000+ Lives",
            dateLabel = "30-Year Milestone",
            region = "United Kingdom",
            summary = "Marking three decades of the NHS Organ Donor Register, official figures celebrate over 100,000 people given a second chance through transplantation.",
            fullStoryParagraphs = listOf(
                "Commemorating the 30th anniversary of the UK Organ Donor Register, NHS Blood and Transplant highlighted that more than 100,000 transplant recipients have received life-saving organs since the register began.",
                "Health leaders emphasized that while medical preservation and surgical techniques have advanced dramatically, transplantation begins with everyday human compassion—people taking two minutes to confirm their decision and talk openly at home.",
                "Because organ matching often requires compatible blood and tissue types, raising awareness across every cultural and ethnic community helps ensure fairer, shorter waits for all patients."
            ),
            keyTakeaway = "Three decades of verified outcomes prove that public registers save tens of thousands of lives when paired with community dialogue.",
            sourceName = "NHS Blood and Transplant",
            sourceUrl = "https://www.nhsbt.nhs.uk"
        ),
        AwarenessNewsItem(
            id = "news_nhs_eashan_diversity",
            title = "Eashan's Legacy: Saving Three Lives & Inspiring Diverse Community Conversations",
            category = "Community Campaigns",
            impactBadge = "3 Lives Saved",
            dateLabel = "Community Spotlight",
            region = "United Kingdom",
            summary = "After Eashan saved three people through organ donation, his family joined awareness efforts encouraging Black and South Asian families to discuss donation.",
            fullStoryParagraphs = listOf(
                "Eashan, a young man with Down's syndrome, gave the gift of life to three transplant recipients after his passing. His family chose to share his story publicly to encourage open, respectful conversations about organ donation within South Asian and ethnic minority communities.",
                "Public health agencies consistently note that patients from Black, Asian, and minority ethnic backgrounds often wait longer for compatible organs because the best blood and tissue matches frequently come from donors of similar ancestry.",
                "Stories like Eashan's help dispel cultural misconceptions and remind families that compassion transcends every barrier."
            ),
            keyTakeaway = "Awareness across every community helps improve biological compatibility and reduces waiting times for patients in need.",
            sourceName = "NHS Organ Donation Awareness",
            sourceUrl = "https://www.organdonation.nhs.uk"
        ),
        AwarenessNewsItem(
            id = "news_hrsa_ripple_effect",
            title = "The Ripple Effect of One Yes: Saving Up to 8 Lives & Healing Over 75 More",
            category = "Lives Saved",
            impactBadge = "Up to 8 + 75 Lives",
            dateLabel = "HRSA Awareness Guide",
            region = "United States",
            summary = "Learn how a single deceased donor's solid organs, corneas, and tissues create a life-changing ripple across dozens of families.",
            fullStoryParagraphs = listOf(
                "According to the U.S. Health Resources and Services Administration (HRSA) via OrganDonor.gov, one deceased organ donor can save up to eight lives by donating vital organs—including the heart, two lungs, liver, two kidneys, pancreas, and small intestine.",
                "Beyond solid organs, tissue donation—such as corneas, skin, bone, tendons, and heart valves—can restore sight to the blind, help burn survivors heal, and rebuild mobility for more than 75 additional people.",
                "Every awareness conversation matters: sharing accurate facts replaces fear with understanding and helps families make informed, compassionate decisions."
            ),
            keyTakeaway = "Understanding both organ and tissue donation shows just how far one compassionate, informed decision can reach.",
            sourceName = "HRSA / OrganDonor.gov",
            sourceUrl = "https://www.organdonor.gov"
        )
    )
}
