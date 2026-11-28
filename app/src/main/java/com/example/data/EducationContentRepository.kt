package com.example.data

object EducationContentRepository {

    val mythsVsFacts: List<MythFact> = listOf(
        MythFact(
            id = "mf_care_quality",
            category = "Medical Care",
            myth = "If emergency doctors know I am a registered donor, they will not try as hard to save my life.",
            fact = "Your life always comes first. Emergency and critical care teams focus exclusively on saving you and are completely separate from organ donation and transplant teams. Donation is considered only after all life-saving efforts have failed and death is legally declared.",
            source = "HRSA / OrganDonor.gov"
        ),
        MythFact(
            id = "mf_age_limit",
            category = "Eligibility",
            myth = "I am too old or have a medical condition, so I cannot be an organ or tissue donor.",
            fact = "There is no strict upper age limit for registering your wish to donate. Medical professionals evaluate organ and tissue suitability at the time of death based on clinical health—not age alone. Even if one organ cannot be donated, corneas or other tissues may still help others.",
            source = "HRSA / OrganDonor.gov"
        ),
        MythFact(
            id = "mf_cost_family",
            category = "Costs & Families",
            myth = "My family will be charged extra hospital bills if I donate my organs.",
            fact = "There is no cost to the donor's family for organ, eye, or tissue donation. Medical expenses related strictly to the donation recovery process are covered by the organ procurement organization or recipient's insurance—never the donor's family.",
            source = "HRSA / OrganDonor.gov"
        ),
        MythFact(
            id = "mf_funeral",
            category = "Respect & Dignity",
            myth = "Organ donation prevents having an open-casket funeral.",
            fact = "Donors are treated with the highest respect and dignity throughout surgical recovery. Trained medical professionals take great care so that normal funeral arrangements, including open-casket viewing, remain possible.",
            source = "HRSA / OrganDonor.gov"
        ),
        MythFact(
            id = "mf_fairness",
            category = "Allocation",
            myth = "Wealthy or famous people can buy their way to the top of the transplant list.",
            fact = "In regulated national systems such as OPTN (U.S.), NOTTO (India), and NHSBT (UK), organ allocation follows strict, transparent medical criteria—such as medical urgency, biological compatibility, time waiting, and geography. Wealth, fame, and social status are never factors, and buying or selling organs is illegal.",
            source = "OPTN / WHO Guiding Principles"
        ),
        MythFact(
            id = "mf_religion",
            category = "Faith & Culture",
            myth = "My religion does not support organ donation.",
            fact = "Most major world religions support organ and tissue donation as an act of compassion and generosity, or leave the decision to the individual and their family. If you have questions, speaking with your faith leader can provide personal clarity.",
            source = "HRSA / OrganDonor.gov"
        )
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            id = "faq_register",
            category = "Getting Started",
            question = "Does LifeLink register me as an official organ donor?",
            answer = "No. LifeLink is strictly an educational and awareness app. To officially register your donation decision, please use your country or state's authorized government portal—such as OrganDonor.gov (U.S.), NOTTO (India), or NHS Organ Donation (UK)—and inform your family of your wishes.",
            source = "LifeLink Transparency Policy"
        ),
        FaqItem(
            id = "faq_living_vs_deceased",
            category = "Donation Types",
            question = "What is the difference between living and deceased donation?",
            answer = "Deceased donation happens after a person passes away and medical teams confirm clinical eligibility. Living donation occurs when a healthy adult voluntarily donates a kidney or a portion of their liver while alive, after undergoing thorough independent medical and psychological evaluation at an authorized transplant center.",
            source = "HRSA / OrganDonor.gov"
        ),
        FaqItem(
            id = "faq_family_talk",
            category = "Family",
            question = "Why is it important to tell my family about my decision?",
            answer = "Even if you register through an official registry, sharing your wishes openly with loved ones removes uncertainty during a difficult time and helps them honor your decision with peace of mind.",
            source = "HRSA / OrganDonor.gov"
        ),
        FaqItem(
            id = "faq_change_mind",
            category = "Consent",
            question = "Can I change my mind after registering on an official registry?",
            answer = "Yes. Official government registries allow you to update or withdraw your consent at any time. Be sure to let your family know if your decision changes.",
            source = "Official National Registries"
        ),
        FaqItem(
            id = "faq_waitlist",
            category = "Recipients",
            question = "How does someone join an official transplant waiting list?",
            answer = "A person cannot self-enroll online. First, a physician refers the patient to an authorized transplant center. The center's multidisciplinary team conducts medical, surgical, and psychosocial evaluations to determine if transplantation is safe and appropriate before adding the patient to the official national waiting list.",
            source = "OPTN / HRSA"
        ),
        FaqItem(
            id = "faq_who_pays_living",
            category = "Living Donation",
            question = "Are living donors protected during the evaluation process?",
            answer = "Yes. Authorized transplant centers assign an Independent Living Donor Advocate (ILDA) whose sole role is to protect the potential living donor's health, privacy, and voluntary choice—and a donor can pause or stop the process confidentially at any point.",
            source = "OPTN Living Donation Guidelines"
        ),
        FaqItem(
            id = "faq_brain_death",
            category = "Medical Process",
            question = "How is death confirmed before deceased organ donation?",
            answer = "Physicians independent of the transplant team follow strict, standardized clinical protocols and neurological testing to confirm death before organ recovery can ever proceed.",
            source = "HRSA / OrganDonor.gov"
        ),
        FaqItem(
            id = "faq_privacy",
            category = "App Privacy",
            question = "Does LifeLink collect my medical records or personal health data?",
            answer = "No. LifeLink never asks for or stores medical records, blood types, health diagnoses, or government ID numbers. Only non-sensitive UI preferences (such as dark mode or saved educational articles) remain locally on your device.",
            source = "LifeLink Privacy Commitment"
        )
    )

    val articles: List<EducationArticle> = listOf(
        EducationArticle(
            id = "art_guide_basics",
            title = "Understanding Organ & Tissue Donation: A Simple Guide",
            category = "Donor Basics",
            readTimeMinutes = 4,
            summary = "Learn what organ and tissue donation involves, which organs can help others, and why informed awareness saves lives.",
            sections = listOf(
                ArticleSection(
                    heading = "What Is Organ Donation?",
                    body = "Organ donation is the voluntary process of giving a healthy organ or tissue to help someone whose own organ has failed. Organs that can be transplanted include the kidneys, liver, heart, lungs, pancreas, and intestines. Tissues such as corneas, skin, bone, and heart valves can also restore sight, mobility, and comfort."
                ),
                ArticleSection(
                    heading = "Why Awareness Matters",
                    body = "Although many people support organ donation in principle, far fewer take the step to learn the facts, register with an official government portal, and discuss their wishes with family members. Clear, compassionate education helps replace fear and misinformation with confidence."
                ),
                ArticleSection(
                    heading = "Informed Consent & Official Registries",
                    body = "Always register only through official national or state healthcare registries—never through unofficial forms or third-party apps. Once registered, share your decision with loved ones so your wishes are clearly understood."
                )
            ),
            source = "Adapted from HRSA / OrganDonor.gov Educational Materials"
        ),
        EducationArticle(
            id = "art_family_conversation",
            title = "How to Talk With Your Family About Your Wishes",
            category = "Family & Community",
            readTimeMinutes = 3,
            summary = "Practical, compassionate tips for starting an open conversation with loved ones about organ donation.",
            sections = listOf(
                ArticleSection(
                    heading = "Choose a Calm Moment",
                    body = "Bring up the topic during an ordinary, relaxed moment—such as renewing a driver's license or discussing general health preferences—rather than waiting for a medical crisis."
                ),
                ArticleSection(
                    heading = "Share Your 'Why'",
                    body = "Explain what inspired your decision in your own words. Sharing your personal values helps loved ones connect emotionally with your wish to help others."
                ),
                ArticleSection(
                    heading = "Listen to Questions With Empathy",
                    body = "Family members may hold common myths or worries. Invite their questions without pressure and explore verified educational resources together."
                )
            ),
            source = "Community Awareness Best Practices (OrganDonor.gov)"
        ),
        EducationArticle(
            id = "art_living_donation",
            title = "Living Donation Explained: Safety, Evaluation & Recovery",
            category = "Living Donation",
            readTimeMinutes = 5,
            summary = "An overview of living kidney and liver donation, independent donor advocacy, and what clinical evaluations involve.",
            sections = listOf(
                ArticleSection(
                    heading = "Which Organs Can Be Donated While Living?",
                    body = "Healthy adults can donate one of their two kidneys or a segment of their liver. Because the liver regenerates and a single healthy kidney sustains normal life, living donation can shorten waiting times for recipients."
                ),
                ArticleSection(
                    heading = "Independent Medical Evaluation",
                    body = "Authorized transplant centers perform comprehensive physical, laboratory, imaging, and psychological evaluations to ensure donation is safe for the donor. An Independent Living Donor Advocate supports the donor's rights throughout."
                ),
                ArticleSection(
                    heading = "Voluntary & Confidential Choice",
                    body = "Living donation must always be completely voluntary and free of coercion or financial payment. A potential donor may choose to pause or withdraw confidentially at any stage."
                )
            ),
            source = "OPTN & HRSA Living Donation Resources"
        ),
        EducationArticle(
            id = "art_recipient_pathway",
            title = "Navigating the Transplant Journey as a Patient or Caregiver",
            category = "Recipient Support",
            readTimeMinutes = 5,
            summary = "Key steps from physician referral and transplant center evaluation to building a strong caregiver support plan.",
            sections = listOf(
                ArticleSection(
                    heading = "Step 1: Referral to an Authorized Center",
                    body = "Start by speaking with your primary specialist (such as a cardiologist, nephrologist, hepatologist, or pulmonologist). They can refer you to one or more authorized transplant centers suited to your medical needs."
                ),
                ArticleSection(
                    heading = "Step 2: Multidisciplinary Evaluation",
                    body = "You will meet transplant physicians, surgeons, coordinators, social workers, and financial counselors. Together, they assess overall health, review medications, and explain expected recovery and post-transplant care."
                ),
                ArticleSection(
                    heading = "Step 3: Staying Ready & Supported",
                    body = "While waiting, keeping scheduled checkups, updating contact information with your transplant coordinator, and organizing a trusted caregiver network help ensure readiness when a compatible organ becomes available."
                )
            ),
            source = "OPTN Patient Education Guidelines"
        ),
        EducationArticle(
            id = "art_cornea_sight",
            title = "The Gift of Sight: How Cornea Donation Works",
            category = "Organ Spotlight",
            readTimeMinutes = 3,
            summary = "Discover how corneal tissue donation restores vision and why nearly anyone can consider eye donation.",
            sections = listOf(
                ArticleSection(
                    heading = "Restoring Clarity",
                    body = "The cornea acts like the clear window at the front of the eye. When disease or trauma clouds that window, a corneal transplant replaces the damaged tissue with healthy donated corneal tissue."
                ),
                ArticleSection(
                    heading = "Broad Eligibility",
                    body = "Unlike solid organs, cornea donation does not require blood-type matching. Many people with glasses, prior cataract surgery, or chronic illnesses can still be eligible cornea donors."
                )
            ),
            source = "HRSA & Eye Bank Public Education"
        )
    )

    val donationProcessSteps: List<DonationStep> = listOf(
        DonationStep(
            stepNumber = 1,
            title = "Learn Verified Facts",
            subtitle = "Understand how donation works",
            description = "Explore trusted medical resources to learn about deceased donation, living donation, and eye/tissue donation without myths or pressure."
        ),
        DonationStep(
            stepNumber = 2,
            title = "Use an Official Registry",
            subtitle = "Authorized government portals only",
            description = "If you choose to become a donor, record your wish through your region's official government registry (such as OrganDonor.gov, NOTTO, or NHSBT)."
        ),
        DonationStep(
            stepNumber = 3,
            title = "Share With Loved Ones",
            subtitle = "Make your wishes known",
            description = "Tell your family and close friends about your decision so they understand and feel comfortable honoring your wishes."
        ),
        DonationStep(
            stepNumber = 4,
            title = "Clinical Evaluation & Care",
            subtitle = "Strict medical separation",
            description = "In a hospital setting, life-saving care always comes first. Donation eligibility is assessed only after death is confirmed by an independent medical team."
        ),
        DonationStep(
            stepNumber = 5,
            title = "Fair Matching & Renewal",
            subtitle = "Regulated national allocation",
            description = "Authorized procurement organizations match organs fairly using medical urgency and compatibility criteria, helping recipients begin a new chapter."
        )
    )

    val donorAwarenessChecklist: List<AwarenessChecklistItem> = listOf(
        AwarenessChecklistItem(
            id = "chk_read_basics",
            title = "Learn the basics of organ & tissue donation",
            description = "Understand the difference between living, deceased, and cornea donation."
        ),
        AwarenessChecklistItem(
            id = "chk_review_myths",
            title = "Review common Myths vs. Facts",
            description = "Separate medical facts from common misconceptions."
        ),
        AwarenessChecklistItem(
            id = "chk_check_registry",
            title = "Locate my region's official government registry",
            description = "Verify the authentic public portal for your country or state."
        ),
        AwarenessChecklistItem(
            id = "chk_talk_family",
            title = "Talk openly with my family about my wishes",
            description = "Let loved ones know your decision clearly and calmly."
        )
    )

    val recipientQuestionsChecklist: List<String> = listOf(
        "What tests and consultations are included in my transplant evaluation?",
        "How many transplants of this type does this authorized center perform each year?",
        "What support resources (social workers, dietitians, financial counselors) are available?",
        "Is living donation an option for my condition, and how are living donors evaluated?",
        "How should my family and caregivers prepare for recovery and follow-up visits?",
        "What is the best way to reach my transplant coordinator with urgent questions?"
    )

    val recipientJourneySteps: List<DonationStep> = listOf(
        DonationStep(
            stepNumber = 1,
            title = "Specialist Referral",
            subtitle = "Speak with your physician",
            description = "Your specialist evaluates whether transplantation may be appropriate and refers you to an authorized transplant hospital."
        ),
        DonationStep(
            stepNumber = 2,
            title = "Authorized Center Evaluation",
            subtitle = "Comprehensive team review",
            description = "Transplant doctors, surgeons, nurses, and social workers review your overall health, readiness, and caregiver support plan."
        ),
        DonationStep(
            stepNumber = 3,
            title = "Official Waiting List Placement",
            subtitle = "Regulated national allocation",
            description = "If approved by the center's multidisciplinary committee, the hospital registers you on the official national waiting list."
        ),
        DonationStep(
            stepNumber = 4,
            title = "Ongoing Preparation & Support",
            subtitle = "Stay healthy and connected",
            description = "Maintain regular checkups, keep contact details updated with your coordinator, and lean on patient support groups."
        )
    )
}
