> **Purpose:** Firestore collections, document schemas, seed JSON for all 10 species + 2 categories, local Python Admin SDK import steps, and bundled JSON fallback format.
> **Owner Agent:** Data Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md), [source/README.md](./source/README.md)

# DATA_MODEL.md — Firestore Schema & Seed Data

Exact collection names, document IDs, and field names are governed by [CONTRACTS.md](./CONTRACTS.md).

---

## 1. Firestore Collections & Implemented Catalog (`schema_version = 2`)

### Collection `fish_categories`
* **Document IDs:** `edible`, `not_recommended_hazardous`
* **Fields:** `id`, `name_en`, `name_ceb`, `description_en`, `description_ceb`

### Collection `fish_species` (10 Updated Species)
Implemented in `android-app/app/src/main/assets/seed_fish_catalog.json` (`schema_version = 2`) with bundled `res/drawable/fish_*.jpg` reference images:

1. **Milkfish (`bangus`)** — *Chanos chanos* | **Edible** | Local Names: *Bangus, Awa, Sabalo (adult)* | Habitat: Coastal waters, estuaries, lagoons, and fishponds.
2. **Indian Oil Sardine (`tamban_tuloy`)** — *Sardinella longiceps* | **Edible** | Local Names: *Tamban, Tunsoy, Hawol-hawol, Kasig* (plus *Tamban tuloy*) | Habitat: Tropical coastal waters and open seas.
3. **Rabbitfish (`danggit`)** — *Siganus canaliculatus* *(suggested representative species)* | **Edible** | Local Names: *Danggit, Samaral, Balawis* | Habitat: Coral reefs, seagrass beds, and mangroves.
4. **Mackerel Tuna (`tulingan`)** — *Euthynnus affinis* | **Edible** | Local Names: *Tulingan, Tulingan Puti, Kawakawa, Barilis* | Habitat: Tropical coastal and offshore waters.
5. **Parrotfish (`mulmul`)** — Subfamily *Scaridae* | **Edible** | Local Names: *Mol-mol, Mulmol, Loro* | Habitat: Coral reefs, lagoons, and shallow marine waters.
6. **Stonefish (`gatasan`)** — *Synanceia verrucosa* | **Not Edible (`Not Recommended (Hazardous)`)** | Local Names: *Stonefish, Bantol (regional name), Noog-noog (regional name)* | Habitat: Coral reefs, rocky bottoms, and sandy seabeds.
7. **Lionfish (`lionfish`)** — *Pterois volitans* | **Not Edible (`Not Recommended (Hazardous)`)** | Local Names: *Lionfish, Scorpionfish (general group names vary)* | Habitat: Coral reefs, lagoons, and rocky areas.
8. **Bumphead Parrotfish (`taungan`)** — *Bolbometopon muricatum* | **Not Edible (`Not Recommended (Hazardous)`)** | Local Names: *Mameng (usage varies), Mulmol, Loro, Puputan* | Habitat: Coral reefs, reef slopes, and lagoons. *(IUCN Red List: Vulnerable)*
9. **Napoleon Wrasse (`mameng`)** — *Cheilinus undulatus* | **Not Edible (`Not Recommended (Hazardous)`)** | Local Names: *Mameng, Humphead Wrasse, Napoleon Fish* | Habitat: Coral reefs, reef slopes, and lagoons. *(IUCN Red List: Endangered / CITES Appendix II)*
10. **Pufferfish (`buriring`)** — *Arothron manilensis* | **Edible** *(with `Toxic` / `Makahilo` caution badge on `FishDetailScreen`)* | Local Names: *Buriring* | Habitat: Coral reefs, seagrass beds, and coastal waters. *(Safety Note warns of heat-stable tetrodotoxin; consumption is dangerous and not recommended.)*

* **Fields:** `id`, `common_name`, `local_names` (`{ceb:[], tl:[], en:[]}`), `scientific_name`, `description_en`, `description_ceb`, `habitat`, `habitat_en`, `habitat_ceb`, `safety_info_en`, `safety_info_ceb`, `category`, `caution_label_en` *(optional)*, `caution_label_ceb` *(optional)*, `model_label`, `image_asset`, `verified_source`, `updated_at`

*(Note: `data/firestore/seed_fish_catalog.json` and `data/scripts/seed_firestore.py` are not yet created on disk; sync them directly from `android-app/app/src/main/assets/seed_fish_catalog.json` before Firebase seeding.)*

---

## 2. Full Species Profiles (English Reference)

### 1. Milkfish (`bangus`)
* **Category:** Edible | **Scientific Name:** *Chanos chanos* | **Local Names:** Bangus, Awa, Sabalo (adult)
* **Habitat:** Coastal waters, estuaries, lagoons, and fishponds.
* **Description:** Milkfish has an elongated, streamlined, and silvery body with a deeply forked tail. Its back is usually bluish or greenish, while its belly is silvery white. It has a relatively small mouth without teeth and feeds mainly on algae, plankton, and other small organisms.
* **Safety Information:** Milkfish is commonly consumed in the Philippines and is generally safe when properly handled, cleaned, and thoroughly cooked. It contains numerous small bones, so extra care is needed when eating. Always ensure that the fish is fresh and properly stored to prevent foodborne illness.

### 2. Indian Oil Sardine (`tamban_tuloy`)
* **Category:** Edible | **Scientific Name:** *Sardinella longiceps* | **Local Names:** Tamban tuloy, Tamban, Tunsoy, Hawol-hawol, Kasig (names vary)
* **Habitat:** Tropical coastal waters and open seas.
* **Description:** This fish has a slender, elongated, and silvery body with a bluish upper surface. It has a forked tail, a relatively large eye, and a distinctive dark marking near the gill cover. It feeds mainly on phytoplankton and small crustaceans.
* **Safety Information:** Indian oil sardines are generally safe for human consumption when fresh and properly cooked. They are commonly prepared by frying, drying, smoking, and canning. Proper refrigeration is important because sardines can deteriorate quickly after being caught.

### 3. Rabbitfish (`danggit`)
* **Category:** Edible | **Scientific Name:** *Siganus canaliculatus* *(suggested representative species)* | **Local Names:** Danggit, Samaral, Balawis
* **Habitat:** Coral reefs, seagrass beds, and mangroves.
* **Description:** Rabbitfish have an oval-shaped, laterally compressed body with a small mouth and relatively pointed snout. Their coloration varies depending on the species, but many have brown, greenish, or yellowish bodies with spots or markings. They feed mainly on algae and seagrasses.
* **Safety Information:** Rabbitfish are commonly eaten in the Philippines, particularly as dried fish known as danggit. However, their dorsal, pelvic, and anal fin spines can cause painful puncture wounds. Handle carefully during cleaning and preparation. Proper cooking is recommended before consumption.

### 4. Mackerel Tuna (`tulingan`)
* **Category:** Edible | **Scientific Name:** *Euthynnus affinis* | **Local Names:** Tulingan, Tulingan Puti, Kawakawa, Barilis
* **Habitat:** Tropical coastal and offshore waters.
* **Description:** Mackerel tuna has a streamlined, muscular body with a pointed head, dark bluish upper surface, and silvery underside. Its back has distinctive dark wavy markings. It belongs to the tuna and mackerel family and is an active predator that feeds on smaller fish, squid, and crustaceans.
* **Safety Information:** Mackerel tuna is commonly consumed and can be prepared through grilling, frying, smoking, and cooking in soups. However, tuna and other scombroid fish can develop histamine when improperly stored. Histamine is not destroyed by cooking, so proper chilling immediately after catching is essential.

### 5. Parrotfish (`mulmul`)
* **Category:** Edible | **Scientific Name:** Subfamily *Scaridae* | **Local Names:** Mol-mol, Mulmol, Loro
* **Habitat:** Coral reefs, lagoons, and shallow marine waters.
* **Description:** Parrotfish are recognized by their colorful bodies and distinctive beak-like mouths formed by fused teeth. Their mouth resembles a parrot's beak, which helps them scrape algae from coral surfaces. Their body coloration varies considerably depending on the species and stage of development.
* **Safety Information:** Some parrotfish species are consumed in coastal communities. However, certain reef fish can carry ciguatoxins, which cause ciguatera fish poisoning. The risk depends on species, location, and local reef conditions. Proper cooking does not destroy ciguatoxins. Avoid eating fish from areas with known ciguatera warnings.

### 6. Stonefish (`gatasan`)
* **Category:** Not Edible (`Not Recommended (Hazardous)`) | **Scientific Name:** *Synanceia verrucosa* | **Local Names:** Stonefish, Bantol (regional name), Noog-noog (regional name)
* **Habitat:** Coral reefs, rocky bottoms, and sandy seabeds.
* **Description:** Stonefish have rough, irregular, and heavily textured bodies that resemble rocks. Their coloration can be brown, gray, or mottled, allowing them to camouflage themselves in their surroundings. They possess strong venomous dorsal fin spines that act as a defense mechanism against predators.
* **Safety Information:** Stonefish are extremely dangerous because their dorsal spines contain potent venom. Accidental contact can cause intense pain, swelling, tissue damage, and potentially life-threatening complications. Never touch or attempt to handle a stonefish. In case of a suspected sting, seek immediate emergency medical attention. Hot-water immersion may be used as first aid while obtaining medical care, following medical guidance.

### 7. Lionfish (`lionfish`)
* **Category:** Not Edible (`Not Recommended (Hazardous)`) | **Scientific Name:** *Pterois volitans* | **Local Names:** Lionfish, Scorpionfish (general group names vary)
* **Habitat:** Coral reefs, lagoons, and rocky areas.
* **Description:** Lionfish have distinctive reddish-brown and white vertical stripes, large fan-like pectoral fins, and long, separated dorsal spines. Their appearance makes them easily recognizable among reef fish. They feed on smaller fish, shrimp, and other small marine animals.
* **Safety Information:** Lionfish have venomous spines located on their dorsal, pelvic, and anal fins. Their stings can cause severe pain, swelling, and other medical complications. However, their flesh itself is not venomous. Lionfish are eaten in some regions after careful removal of venomous spines and proper handling.

### 8. Bumphead Parrotfish (`taungan`)
* **Category:** Not Edible (`Not Recommended (Hazardous)`) | **Scientific Name:** *Bolbometopon muricatum* | **Local Names:** Mameng (usage varies), Mulmol, Loro, Puputan
* **Habitat:** Coral reefs, reef slopes, and lagoons.
* **Description:** The bumphead parrotfish is the largest species of parrotfish. It has a large, thick body, a distinctive bulbous forehead, and a beak-like mouth. Adults usually have grayish-green or dark green coloration. They feed on algae, coral material, and other organisms found on reef surfaces.
* **Safety Information:** Bumphead parrotfish are not inherently poisonous. However, they are classified as Vulnerable (VU) on the IUCN Red List, with a decreasing population trend. They are particularly vulnerable to overfishing because of their slow population recovery and long generation time.

### 9. Napoleon Wrasse (`mameng`)
* **Category:** Not Edible (`Not Recommended (Hazardous)`) | **Scientific Name:** *Cheilinus undulatus* | **Local Names:** Mameng, Humphead Wrasse, Napoleon Fish
* **Habitat:** Coral reefs, reef slopes, and lagoons.
* **Description:** Napoleon wrasse is a large reef fish recognized by its prominent forehead hump, thick lips, and large body. Adults typically have greenish, bluish, or grayish coloration. It is one of the largest species in the wrasse family and can grow to more than two meters in length.
* **Safety Information:** Napoleon wrasse is not inherently venomous. However, it is classified as Endangered (EN) on the IUCN Red List and is listed under Appendix II of CITES. Large reef fish can also present ciguatera poisoning risks depending on their location and feeding environment.

### 10. Pufferfish (`buriring`)
* **Category:** Edible *(flagged `Toxic` / `Makahilo` on Detail)* | **Scientific Name:** *Arothron manilensis* | **Local Names:** Buriring
* **Habitat:** Coral reefs, seagrass beds, and coastal waters.
* **Description:** A small-sized pufferfish with a rounded body, brownish or greenish-gray upper surface, whitish belly, and several narrow dark stripes along its body. Its skin is covered with small prickles, and it can inflate its body when threatened.
* **Safety Information:** This species is considered poisonous to eat and may contain tetrodotoxin, a powerful neurotoxin that can cause numbness, paralysis, breathing difficulties, and death. Ordinary cooking, boiling, or frying cannot reliably destroy the toxin. Although Buriring is traditionally consumed in some communities, consumption is dangerous and not recommended.

---

## 3. Importing Seed Data into Cloud Firestore (Free Tier, Windows Laptop)
Two zero-cost ways to import `seed_fish_catalog.json`:
1. **Recommended (Repeatable & Fast): Python Admin SDK Script (`data/scripts/seed_firestore.py`)**
   * Download a Service Account JSON from **Firebase Console → Project Settings → Service Accounts → Generate new private key**. Save it locally outside Git (e.g., `data/secrets/serviceAccountKey.json`, gitignored).
   * Run once from Windows PowerShell (`python data/scripts/seed_firestore.py`).
2. **Alternative (No Python Setup): Manual Firebase Console Entry**
   * Create `fish_categories` (2 docs) and `fish_species` (10 docs) manually in the Firestore Data tab using exact document IDs above.

### Commented Python Seeder Skeleton (`data/scripts/seed_firestore.py`)

```python
# data/scripts/seed_firestore.py
# Run once locally from Windows 11 laptop; NEVER commit serviceAccountKey.json
import json
from pathlib import Path
import firebase_admin
from firebase_admin import credentials, firestore

KEY_PATH = Path("data/secrets/serviceAccountKey.json")
SEED_PATH = Path("android-app/app/src/main/assets/seed_fish_catalog.json")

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

    print(f"Done seeding {len(payload['fish_categories'])} categories and {len(payload['fish_species'])} species.")

if __name__ == "__main__":
    main()
```
