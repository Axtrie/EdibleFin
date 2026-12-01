package com.ediblefin.app.ui

import com.ediblefin.app.data.model.ClassificationUiState
import com.ediblefin.app.data.model.FishSpecies
import com.ediblefin.app.data.model.LocalNames
import com.ediblefin.app.data.model.PredictionCandidate

/**
 * Realistic mock data used by Jetpack Compose `@Preview` functions across UI screens.
 * Contains representative Olango Island species adhering to docs/CONTRACTS.md.
 */
object PreviewSampleData {

    val SampleParrotfish = FishSpecies(
        id = "parrotfish",
        commonName = "Parrotfish",
        localNames = LocalNames(
            ceb = listOf("Molmol", "Mulmul"),
            tl = listOf("Loro"),
            en = listOf("Parrotfish")
        ),
        scientificName = "Subfamily Scarinae (family Labridae)",
        descriptionEn = "Colorful reef fish with fused, beak-like teeth used to graze algae on coral reefs. A common catch sold in Olango Island markets.",
        descriptionCeb = "Mabulokong isda sa gasang nga may sama sa sungo nga ngipon nga mokaon og lumot sa gasang. Kasagarang ibaligya sa merkado sa Isla sa Olango.",
        habitat = "Coral reefs, shallow lagoons, seagrass beds",
        safetyInfoEn = "Generally edible and consumed locally in Olango. Must be sourced fresh from clean reef waters.",
        safetyInfoCeb = "Kasagarang makaon ug gikaon sa Olango. Siguroha nga presko ug gikan sa limpyo nga kadagatan.",
        category = FishSpecies.CATEGORY_EDIBLE,
        modelLabel = "parrotfish",
        imageAsset = "fish_parrotfish",
        verifiedSource = "Bureau of Fisheries and Aquatic Resources (BFAR) Region 7",
        updatedAt = "2026-11-26T00:00:00Z"
    )

    val SampleStonefish = FishSpecies(
        id = "stonefish",
        commonName = "Stonefish",
        localNames = LocalNames(
            ceb = listOf("Buliring", "Gatasan"),
            tl = listOf("Lapo-lapong bato"),
            en = listOf("Reef Stonefish")
        ),
        scientificName = "Synanceia verrucosa",
        descriptionEn = "Master of camouflage with venomous dorsal spines blending seamlessly into reef rocks. Found in shallow coastal waters.",
        descriptionCeb = "Hawod motago nga isda nga dunay makahilong tunok sa likod nga motakdo sa bato sa gasang. Makit-an sa mabaw nga kadagatan.",
        habitat = "Shallow coral reefs, rocky crevices, tide pools",
        safetyInfoEn = "EXTREMELY HAZARDOUS. Dorsal spines carry potent neurotoxins that cause severe pain and tissue necrosis. Not recommended for consumption.",
        safetyInfoCeb = "DELIKADO KAAYO. Ang mga tunok dunay kusog nga hilo nga makahatag og grabeng kasakit. Dili girekomendar nga kan-on.",
        category = FishSpecies.CATEGORY_HAZARDOUS,
        modelLabel = "stonefish",
        imageAsset = "fish_stonefish",
        verifiedSource = "FishBase & BFAR Poisonous Fish Advisory",
        updatedAt = "2026-11-26T00:00:00Z"
    )

    val SampleBulletTuna = FishSpecies(
        id = "bullet_tuna",
        commonName = "Bullet Tuna",
        localNames = LocalNames(
            ceb = listOf("Tulingan", "Bodboron"),
            tl = listOf("Tulingan"),
            en = listOf("Bullet Tuna")
        ),
        scientificName = "Auxis rochei",
        descriptionEn = "Small, streamlined dark-fleshed tuna found in open pelagic and coastal waters.",
        descriptionCeb = "Gamay ug paspas molangoy nga isda nga itom-itom og unod nga makit-an sa lawod ug baybayon.",
        habitat = "Open pelagic coastal waters",
        safetyInfoEn = "Edible staple fish. Prepare and chill promptly to avoid histamine/scombroid reaction.",
        safetyInfoCeb = "Makaon nga isda. Imbargo og dali sa yelo aron dili madaot.",
        category = FishSpecies.CATEGORY_EDIBLE,
        modelLabel = "bullet_tuna",
        imageAsset = "fish_bullet_tuna",
        verifiedSource = "BFAR Marine Resources Catalog",
        updatedAt = "2026-11-26T00:00:00Z"
    )

    val SampleSpeciesList: List<FishSpecies> = listOf(
        SampleParrotfish,
        SampleStonefish,
        SampleBulletTuna
    )

    val SampleEdibleUiState = ClassificationUiState(
        isLoading = false,
        primarySpecies = SampleParrotfish,
        primaryConfidence = 0.94f,
        isUnableToIdentify = false,
        top3 = listOf(
            PredictionCandidate("parrotfish", "Parrotfish (Molmol)", 0.94f),
            PredictionCandidate("bullet_tuna", "Bullet Tuna (Tulingan)", 0.04f),
            PredictionCandidate("milkfish", "Milkfish (Bangus)", 0.02f)
        ),
        hazardousInTop3Warning = false,
        isOfflineMode = false
    )

    val SampleHazardousUiState = ClassificationUiState(
        isLoading = false,
        primarySpecies = SampleStonefish,
        primaryConfidence = 0.89f,
        isUnableToIdentify = false,
        top3 = listOf(
            PredictionCandidate("stonefish", "Stonefish (Buliring)", 0.89f),
            PredictionCandidate("lionfish", "Lionfish (Lalung)", 0.08f),
            PredictionCandidate("parrotfish", "Parrotfish (Molmol)", 0.03f)
        ),
        hazardousInTop3Warning = true,
        hazardousCandidateName = "Stonefish (Buliring)",
        isOfflineMode = false
    )

    val SampleUnableToIdentifyUiState = ClassificationUiState(
        isLoading = false,
        primarySpecies = null,
        primaryConfidence = 0.42f,
        isUnableToIdentify = true,
        top3 = listOf(
            PredictionCandidate("unknown_not_in_dataset", "Unknown / Not in Dataset", 0.42f),
            PredictionCandidate("parrotfish", "Parrotfish (Molmol)", 0.35f),
            PredictionCandidate("bullet_tuna", "Bullet Tuna (Tulingan)", 0.23f)
        ),
        hazardousInTop3Warning = false,
        isOfflineMode = true
    )
}
