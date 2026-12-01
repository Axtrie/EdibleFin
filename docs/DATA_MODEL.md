> **Purpose:** Firestore collections, document schemas, seed JSON for all 7 species + 2 categories, local Python Admin SDK import steps, and bundled JSON fallback format.
> **Owner Agent:** Data Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md), [source/README.md](./source/README.md)

# DATA_MODEL.md — Firestore Schema & Seed Data

Exact collection names, field names, and contracts are governed by [CONTRACTS.md](./CONTRACTS.md).

---

## 1. Firestore Collections & Implemented Catalog (`schema_version = 2`)

### Collection `fish_categories`
* **Document IDs:** `edible`, `not_recommended_hazardous`
* **Fields:** `id`, `name_en`, `name_ceb`, `description_en`, `description_ceb`

### Collection `fish_species`
* **Implemented in `android-app/app/src/main/assets/seed_fish_catalog.json` (`schema_version = 2`):**
  * **Edible (6):** `bangus` (*Chanos chanos*), `tamban_tuloy` (*Sardinella longiceps*), `danggit` (*Siganus canaliculatus*), `tulingan` (*Euthynnus affinis*), `mulmul` (Subfamily Scaridae), `buriring` (*Arothron manilensis*, carries `caution_label_en: "Toxic"` / `caution_label_ceb: "Makahilo"` rendered on `FishDetailScreen`).
  * **Not Recommended (Hazardous) (4):** `gatasan` (*Synanceia verrucosa* — Stonefish), `lionfish` (*Pterois volitans*), `taungan` (*Bolbometopon muricatum* — Bumphead Parrotfish, IUCN Vulnerable), `mameng` (*Cheilinus undulatus* — Napoleon Wrasse, IUCN Endangered / CITES Appendix II).
  * *(Note: `data/firestore/seed_fish_catalog.json` and `data/scripts/seed_firestore.py` are not yet created on disk; sync them with the `assets/` v2 catalog and verify `VERIFY_BEFORE_BUILD.md` #15 alignment with `labels.txt` before Firebase seeding.)*
* **Fields:** `id`, `common_name`, `local_names` (`{ceb:[], tl:[], en:[]}`), `scientific_name`, `description_en`, `description_ceb`, `habitat`, `habitat_en`, `habitat_ceb`, `safety_info_en`, `safety_info_ceb`, `category`, `caution_label_en` *(optional)*, `caution_label_ceb` *(optional)*, `model_label`, `image_asset`, `verified_source`, `updated_at`

---

## 2. Seed Data JSON (`data/firestore/seed_fish_catalog.json` & Android `assets/seed_fish_catalog.json`)

> **Important:** All facts marked `VERIFY` (especially Cebuano translations and medical/toxin phrasing) must be reviewed against [source/README.md](./source/README.md) before final seeding.

```json
{
  "schema_version": 1,
  "fish_categories": [
    {
      "id": "edible",
      "name_en": "Edible",
      "name_ceb": "Makaon (VERIFY)",
      "description_en": "Species generally recognized as edible. Species-level awareness only; always check freshness.",
      "description_ceb": "Klase sa isda nga kasagarang makaon. Kaalam base sa klase lamang; susiha kanunay kon presko ba. (VERIFY)"
    },
    {
      "id": "not_recommended_hazardous",
      "name_en": "Not Recommended (Hazardous)",
      "name_ceb": "Dili Irekomendar (Delikado) (VERIFY)",
      "description_en": "Species known to carry potent toxins or venomous spines. Avoid handling or consumption.",
      "description_ceb": "Klase sa isda nga adunay hilo o makasakit nga tunok. Likayi ang paghikap o pagkaon. (VERIFY)"
    }
  ],
  "fish_species": [
    {
      "id": "mulmul",
      "common_name": "Parrotfish",
      "local_names": {
        "ceb": ["Molmol", "Mulmul"],
        "tl": ["Loro (VERIFY)"],
        "en": ["Parrotfish"]
      },
      "scientific_name": "Subfamily Scarinae (family Labridae)",
      "description_en": "Colorful reef fish with fused, beak-like teeth used to graze algae on coral reefs. Group-level class covering multiple local parrotfish species.",
      "description_ceb": "Mabulukon nga isda sa kagaangan nga adunay ngipon nga morag sungo sa langgam. Daghang klase sa Molmol ang nasulod niini nga grupo. (VERIFY)",
      "habitat": "Shallow coral reefs and seagrass beds around Olango Island (VERIFY).",
      "safety_info_en": "Generally recognized as edible at the species level. Always inspect gills, eyes, and odor for freshness; EdibleFin cannot verify spoilage or ciguatera.",
      "safety_info_ceb": "Kasagarang makaon base sa klase. Susiha kanunay ang hasang, mata, ug baho kon presko ba; dili masusi sa EdibleFin kon daot o adunay hilo. (VERIFY)",
      "category": "Edible",
      "model_label": "mulmul",
      "image_asset": "fish_mulmul",
      "verified_source": "FishBase vernacular; NFRDI parrotfish (Molmol) stock assessment",
      "updated_at": "2026-11-25T00:00:00Z"
    },
    {
      "id": "tulingan",
      "common_name": "Bullet Tuna",
      "local_names": {
        "ceb": ["Tulingan", "Bodboron (VERIFY)"],
        "tl": ["Tulingan"],
        "en": ["Bullet Tuna", "Frigate Tuna (related)"]
      },
      "scientific_name": "Auxis rochei",
      "description_en": "Small, streamlined dark-fleshed tuna (family Scombridae). In local markets, the name Tulingan may also cover closely related small tunas such as Auxis thazard.",
      "description_ceb": "Gamay ug paspas nga isda sa pamilyang tuna. Sa lokal nga merkado, ang ngalang Tulingan mahimong maglakip sa susamang gagmay nga tuna sama sa Auxis thazard. (VERIFY)",
      "habitat": "Coastal and offshore pelagic waters around Cebu (VERIFY).",
      "safety_info_en": "Scombridae caution (VERIFY): Dark-fleshed tunas can accumulate histamine rapidly if left unchilled or improperly stored. Keep cold and verify freshness.",
      "safety_info_ceb": "Pasidaan sa Scombridae (VERIFY): Ang mga tuna dali makapundo og histamine kon dili mabugnawan dayon. Siguroha nga presko ug maayo ang pagkatipig. (VERIFY)",
      "category": "Edible",
      "model_label": "tulingan",
      "image_asset": "fish_tulingan",
      "verified_source": "FishBase Cebuano vernacular (Auxis rochei); Scombridae storage note VERIFY",
      "updated_at": "2026-11-25T00:00:00Z"
    },
    {
      "id": "tanigue",
      "common_name": "Narrow-barred Spanish Mackerel",
      "local_names": {
        "ceb": ["Tangigue (VERIFY with Olango vendors)", "Tanguigue (VERIFY)"],
        "tl": ["Tanigue"],
        "en": ["Spanish Mackerel", "King Mackerel (local usage)"]
      },
      "scientific_name": "Scomberomorus commerson",
      "description_en": "Elongated, silvery pelagic mackerel (family Scombridae) with vertical dark wavy bars along the sides. Can visually resemble Tulingan in partial views.",
      "description_ceb": "Taas ug pilaknon nga isda sa lawod nga adunay mga pinatindog nga itom nga linya sa kilid. Mahimong masaypan nga Tulingan kon dili klaro ang hulagway. (VERIFY)",
      "habitat": "Coastal reefs, channels, and open pelagic waters (VERIFY).",
      "safety_info_en": "Scombridae caution (VERIFY): Like other Scombridae species, improper storage without ice can trigger histamine buildup. Always verify freshness before purchase.",
      "safety_info_ceb": "Pasidaan sa Scombridae (VERIFY): Sama sa ubang isda niini nga pamilya, mahimong makapundo og histamine kon walay yelo. Susiha kon presko ba. (VERIFY)",
      "category": "Edible",
      "model_label": "tanigue",
      "image_asset": "fish_tanigue",
      "verified_source": "FishBase Tagalog vernacular (Scomberomorus commerson); Cebuano name VERIFY",
      "updated_at": "2026-11-25T00:00:00Z"
    },
    {
      "id": "bangus",
      "common_name": "Milkfish",
      "local_names": {
        "ceb": ["Bangus"],
        "tl": ["Bangus"],
        "en": ["Milkfish"]
      },
      "scientific_name": "Chanos chanos",
      "description_en": "Silvery, streamlined fish with a deeply forked tail and smooth, toothless mouth. Widely farmed and sold across Cebu markets.",
      "description_ceb": "Pilaknon nga isda nga adunay lawom nga pikas sa ikog ug walay ngipon nga baba. Komon kaayo sa mga merkado sa Cebu. (VERIFY)",
      "habitat": "Brackish fishponds, estuaries, and coastal waters (VERIFY).",
      "safety_info_en": "Generally recognized as edible when fresh. Contains numerous fine intramuscular bones; check freshness visually.",
      "safety_info_ceb": "Kasagarang makaon kon presko. Adunay daghang gagmay nga bukog; susiha kon presko sa dili pa paliton. (VERIFY)",
      "category": "Edible",
      "model_label": "bangus",
      "image_asset": "fish_bangus",
      "verified_source": "FishBase (Chanos chanos)",
      "updated_at": "2026-11-25T00:00:00Z"
    },
    {
      "id": "buliring",
      "common_name": "Pufferfish",
      "local_names": {
        "ceb": ["Buliring", "Buriring", "Butiti (VERIFY)"],
        "tl": ["Butete"],
        "en": ["Pufferfish", "Blowfish"]
      },
      "scientific_name": "Family Tetraodontidae (VERIFY exact local species)",
      "description_en": "Round-bodied marine fish capable of inflating with water or air when threatened, with four fused beak-like teeth.",
      "description_ceb": "Lingin og lawas nga isda nga moburot kon mahulga ug adunay upat ka dagkong ngipon. (VERIFY)",
      "habitat": "Shallow coral reefs, seagrass beds, and sandy bottoms (VERIFY).",
      "safety_info_en": "NOT RECOMMENDED (HAZARDOUS): Pufferfish can carry a potent toxin (tetrodotoxin) in organs, skin, and flesh that is NOT destroyed by cooking (VERIFY wording).",
      "safety_info_ceb": "DILI IREKOMENDAR (DELIKADO): Ang buliring mahimong adunay kusog nga hilo sa sulod ug panit nga dili mawala bisan lutoon. Ayaw pagkaon. (VERIFY)",
      "category": "Not Recommended (Hazardous)",
      "model_label": "buliring",
      "image_asset": "fish_buliring",
      "verified_source": "VERIFY exact Tetraodontidae species on Olango + toxin wording",
      "updated_at": "2026-11-25T00:00:00Z"
    },
    {
      "id": "stonefish",
      "common_name": "Stonefish",
      "local_names": {
        "ceb": ["Bantol (VERIFY)", "Lupo (VERIFY)"],
        "tl": ["Lupo (VERIFY)"],
        "en": ["Reef Stonefish", "Stonefish"]
      },
      "scientific_name": "Genus Synanceia",
      "description_en": "Heavily camouflaged, bumpy bottom-dwelling fish resembling encrusted rock or coral rubble.",
      "description_ceb": "Isda nga nagpuyo sa ilawom nga morag bato o guba nga kagaangan ang hitsura tungod sa camouflage niini. (VERIFY)",
      "habitat": "Shallow coral rubble, rocky tide pools, and sandy reef flats (VERIFY).",
      "safety_info_en": "NOT RECOMMENDED (HAZARDOUS): Possesses venomous dorsal fin spines capable of delivering severe, painful stings. Do not touch or step on (VERIFY wording).",
      "safety_info_ceb": "DILI IREKOMENDAR (DELIKADO): Adunay makahilong tunok sa likod nga makahatag og grabeng kasakit kon matunokan o mahikapan. (VERIFY)",
      "category": "Not Recommended (Hazardous)",
      "model_label": "stonefish",
      "image_asset": "fish_stonefish",
      "verified_source": "FishBase Genus Synanceia; Cebuano vernacular & venom wording VERIFY",
      "updated_at": "2026-11-25T00:00:00Z"
    },
    {
      "id": "lionfish",
      "common_name": "Lionfish",
      "local_names": {
        "ceb": ["Lalong (VERIFY)", "Lionfish"],
        "tl": ["Lionfish"],
        "en": ["Lionfish", "Turkeyfish"]
      },
      "scientific_name": "Genus Pterois",
      "description_en": "Strikingly striped reef fish with long, fan-like pectoral fins and prominent needle-like dorsal spines.",
      "description_ceb": "Isda sa kagaangan nga adunay mga guhit-guhit ug taas nga mga kapay nga puno sa talinis nga tunok. (VERIFY)",
      "habitat": "Coral reefs, ledges, and rocky crevices (VERIFY).",
      "safety_info_en": "NOT RECOMMENDED (HAZARDOUS): Long venomous fin spines can cause painful stings even after the fish is dead. Avoid bare-handed handling (VERIFY wording).",
      "safety_info_ceb": "DILI IREKOMENDAR (DELIKADO): Ang iyang mga tunok adunay hilo nga makasakit bisan patay na ang isda. Ayaw hikapa og walay proteksyon. (VERIFY)",
      "category": "Not Recommended (Hazardous)",
      "model_label": "lionfish",
      "image_asset": "fish_lionfish",
      "verified_source": "FishBase Genus Pterois; Cebuano vernacular & venom wording VERIFY",
      "updated_at": "2026-11-25T00:00:00Z"
    }
  ]
}
```

---

## 3. Importing Seed Data into Cloud Firestore (Free Tier, Windows Laptop)
Two zero-cost ways to import `data/firestore/seed_fish_catalog.json`:
1. **Recommended (Repeatable & Fast): Python Admin SDK Script (`data/scripts/seed_firestore.py`)**
   * Download a Service Account JSON from **Firebase Console → Project Settings → Service Accounts → Generate new private key**. Save it locally outside Git (e.g., `data/secrets/serviceAccountKey.json`, gitignored).
   * Run once from Windows PowerShell (`python data/scripts/seed_firestore.py`).
2. **Alternative (No Python Setup): Manual Firebase Console Entry**
   * Create `fish_categories` (2 docs) and `fish_species` (7 docs) manually in the Firestore Data tab using exact document IDs above.

### Commented Python Seeder Skeleton (`data/scripts/seed_firestore.py`)

```python
# data/scripts/seed_firestore.py
# Run once locally from Windows 11 laptop; NEVER commit serviceAccountKey.json
import json
from pathlib import Path
import firebase_admin
from firebase_admin import credentials, firestore

KEY_PATH = Path("data/secrets/serviceAccountKey.json")
SEED_PATH = Path("data/firestore/seed_fish_catalog.json")

def main():
    cred = credentials.Certificate(str(KEY_PATH))
    firebase_admin.initialize_app(cred)
    db = firestore.client()

    payload = json.loads(SEED_PATH.read_text(encoding="utf-8"))

    for cat in payload["fish_categories"]:
        db.collection("fish_categories").document(cat["id"]).set(cat)
        print(f"Upserted fish_categories/{cat['id']}")

    for sp in payload["fish_species"]:
        db.collection("fish_species").document(sp["id"]).set(sp)
        print(f"Upserted fish_species/{sp['id']}")

    print("Done seeding 2 categories and 7 species.")

if __name__ == "__main__":
    main()
```
