# Originality review — what is ours and what still needs clearance

Reviewed 22 December 2026. This is a product/provenance review, **not legal advice** and not
a trademark clearance opinion.

## What makes this app its own

- **Product idea and voice:** a local-first “quest” where progress is shown by a gentle
  walking figure, a Diary, seasonal Focus Paths and a wrap-up handoff. The path is explicitly
  a focus for a season, not an app expiry date. This is distinct from subscription
  score/tier frameworks.
- **Original feature combination:** a seven-day meal plan that feeds an automatic weekly
  shopping list by aisle; a Quest Walker that follows weight progress and navigation; Focus
  Paths that remain open after their block; day-wrap notes and next-day handoff; a fully
  free, no-account, no-ad model.
- **Local content:** the food/meal library is built around everyday East African ingredients
  and dishes such as mukene, dodo, nakati and matooke, alongside ordinary recipes and home
  workouts. This is not a translation of a Western subscription food catalogue.
- **Visual identity:** a custom green compass/leaf icon (`icon.svg` and PNG exports), dark
  green card system, and a hand-built Quest Walker. The app bundles no stock photography,
  no external logo files and no remote font files; system fonts and system emoji are used.
- **Own copy and structure:** the onboarding, health wording, caution copy, privacy policy
  and Play listing were written for this app. The PWA runs from its own bundled HTML/CSS/JS.
  There are no analytics, advertising or account SDKs.

The shipping UI (`index.html`, `manifest.json`, `privacy.html`, Android resources) contains
no Competitor, Life Score, Noom, MyFitnessPal, WeightWatchers, Fitbit or similar competitor
names/logos. A repository text search found “competitor” only in developer documentation's old
branch name; that line has been replaced. The branch itself is still called `metabolic-quest-v5` and
an early commit message mentions it. Neither is inside the APK, but rename the branch before
making the repository a public portfolio if you want clean provenance.

## Generic category elements we do not claim

Calorie/macro budgets, a food diary, weight tracking, meal plans, shopping lists, a bottom
tab bar and general habit advice are common in health apps and are not by themselves
distinctive. Copyright protects specific expression and trademark protects source
identifiers — not the general idea of a diet tracker.

## Name check and remaining risk

- A quick public Google Play search for **“Metabolic Quest”** returned many “Quest” apps
  but no exact-match Metabolic Quest fitness listing at the time checked. That is a weak
  signal, not a clearance search: Play search is not exhaustive and listings change.
- There is an unrelated older **METABOQUEST** mark for pharmaceuticals (US serial
  78114948) and Meta holds **META QUEST** / **QUEST** trademark rights in software and
  fitness-related classes. “Quest” is therefore a crowded word in technology branding.
- **Do not assume the name is safe.** Before launch or a trademark filing, ask a qualified
  trademark professional to search your launch countries and Nice classes (typically 9,
  41 and 44 for software/health services), and check company/domain registrations. The
  lowest-risk option is a coined name that does not contain “Quest”.
- I did not rename the product because “Metabolic Quest”, “Asha’s Quest”, “Quest Walker”
  and existing saved state all use that name. If a clearance search is unfavourable, a
  deliberate rebrand is the safe route; do not simply add a tiny disclaimer and rely on it.

## What we added to reinforce independence

- Footer now says: *“Independent app — not affiliated with or endorsed by any other health
  platform.”*
- Privacy policy footer says the same and links to the developer's public issue tracker.
- The app's claims remain general estimates and habits; the footer says it is not a medical
  device or medical advice. This is a store-policy issue as well as an originality one.
- `README.md` now refers to the “v5 Metabolic Quest PWA” and not the old developer branch.

## Housekeeping for a public launch

- Keep the **debug-signed test APK** in `dist` as internal QA only, and upload the Play
  **AAB** built under your upload key instead. Never upload or
  commit the keystore; keep proof of original creation (source history, icon source and date).
- Only use your own screenshots, UI, copy and icon in the store listing. Do not put
  competitor screenshots, names, star ratings or logos beside your app in any asset.
- Check that no user test data (the emulator's sample 7,842 steps / 7h 30m sleep, “Asha”)
  is used in public marketing screenshots. Use a neutral demo profile for store imagery.
- If you later add third-party libraries, fonts, photos or music, keep their licences and
  attribution with the project.
