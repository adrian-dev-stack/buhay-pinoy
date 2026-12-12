# Buhay Pinoy — Filipino Life Simulator

**Buhay Pinoy** is a BitLife-style life simulator for Android where players live out an entire Filipino life from childhood to old age in natural Taglish—juggling monthly household bills, education tracks, Pinoy careers, family obligations, side hustles, and unpredictable AI-generated plot twists saved to the cloud.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> All core product preferences from our discovery check-in are locked in below. One setup step will appear when we begin building: enabling **Firebase** (Firestore, Google Sign-In, and Firebase AI Logic) via the built-in setup prompt so cloud saves and AI surprise events work live without any manual API keys.

- **Confirmed Decision — Dialogue & Language**: Natural **Taglish** (conversational mix of English and Filipino) across life log entries, event prompts, bills, and choices.
- **Confirmed Decision — Signature Pinoy Mechanics**: Full suite included—**Monthly Bills** (Meralco, water, Wi-Fi, rent/mortgage, *padala*), **Pinoy Careers** (BPO, OFW, sari-sari store, corporate, medical/public), **Education & Exams** (Public/Private, State U / UPCAT, TESDA, PRC Board Exams), **Family & Culture** (*breadwinner* duties, *fiesta*, *utang na loob*, typhoons), and **Hustles & Risks** (online live selling, lotto, 5-6 loans, traffic/commute gambles).
- **Confirmed Decision — Visual Aesthetic**: **Modern Vibrant Pinoy**—warm Manila sunset tones, festive jeepney-inspired accents, crisp BitLife-style chronological story log, and tactile Material 3 cards.
- **Confirmed Decision — Cloud Save & Story Engine**: **Firebase Firestore** cloud save slots (authenticated with Google Sign-In) paired with **Firebase AI Logic** (`gemini-4-hydrogen` + `gemini-3.5-flash-lite` failover) for dynamic, context-aware Taglish surprise life events.

---

## 1. Overview & Core Concept

- **What It Does**: Players create a Filipino character (choosing hometown such as Metro Manila, Cebu, Davao, or Iloilo, plus family background from *iskolar* working-class to *may-kaya*) and advance life **year by year** with a central **"+1 Year / Tumanda"** action. Each year updates their chronological life story log, runs annual household cashflow (salary vs. 12 months of Meralco, water, Wi-Fi, rent, *padala*, and 5-6 loan interest), triggers milestone choices (schooling, board exams, career shifts, OFW deployment, family crises), and weaves in live AI-generated surprise Taglish events tailored to the character's current age, job, balance, and family ties.
- **Target Audience / Persona**: Fans of text-based life simulators like BitLife who want a humorous, relatable, and deeply authentic Philippine experience—where hitting a ₱500,000 savings milestone feels as hard-won as passing the PRC board exam or surviving a surprise Meralco bill spike.
- **Key Value**: Combines the instant, addictive tap-to-age rhythm of BitLife with meaningful Philippine peso budgeting, culturally grounded dilemmas, infinite replayability through AI surprise events, and persistent multi-life cloud saves + a Graveyard/Legacy hall of past Pinoy lives.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Welcome & Google Sign-In**: Clean branded hero screen featuring custom Manila/jeepney artwork, an overview of *Buhay Pinoy*, and a prominent **"Sign in with Google"** button (with silent auto sign-in for returning players).
2. **Life Hub & Character Creation**: Signed-in players resume their active cloud-saved life immediately, switch between saved lives, browse their **Life Legacy / Graveyard** archive of completed lives, or tap **"Bagong Buhay"** to roll a new Filipino character (name, gender, province/city, starting family tier).
3. **Main Life Simulation Loop (BitLife Layout)**:
   - **Top Character Strip**: Avatar badge, Name, Age, Location, Current Job/School, and live **Cash (₱)** + **Net Monthly Cashflow (+/- ₱/mo)** pill.
   - **Chronological Life Log (Center Scroll)**: Crisp yearly journal cards (*"Edad 22 — Fresh Grad Life"*) with color-coded Taglish entries for promotions, paid/unpaid bills, family drama, and AI twist outcomes.
   - **Floating "+1 Taon" Action Button**: Prominent central round action button anchored above the bottom bar, flanked by four quick-access destinations: **Career & School**, **Bills & Bank**, **Pamilya**, and **Hustle & Life**.
   - **5 Vital Stat Bars (Docked Bottom Strip)**: Animated horizontal progress meters for **Kalusugan** (Health), **Saya** (Happiness), **Talino** (Smarts), **Porma** (Looks), and **Pamilya** (Family Ties).
4. **Interactive Event & AI Twist Modal**: When aging up or tapping **"Plot Twist (AI)"**, an elevated choice sheet slides up with a Taglish scenario card, category badge (*AI Surprise*, *Pamilya*, *Trabaho*, *Gastos*, *Sakuna*), and 2–4 distinct choices showing clear narrative intent (and resulting stat/peso feedback toast upon selection).
5. **Bills & Bank ("Bayarin") Sheet/Tab**: Dedicated itemized monthly budget breakdown showing **Meralco (Kuryente)**, **Maynilad/Water**, **Fiber Wi-Fi**, **Rent / Bahay**, **Padala sa Pamilya**, and active **5-6 Loan** dues. Players can toggle lifestyle tiers (e.g., *Fan vs. Aircon*, *Bedspace vs. Condo*, *Generous vs. Tight Padala*), pay off overdue utility bills to avoid disconnection penalties, or take/repay 5-6 loans.
6. **Career, Education & Hustle Hubs**:
   - **Education**: Choose Public vs. Private high school, take the **State U / UPCAT** entrance quiz/roll, enroll in **TESDA** vocational tracks or university degrees (Nursing, IT, Accountancy, Engineering, Hospitality), and sit for **PRC Board Exams**.
   - **Careers**: Apply and climb ladders across **BPO Call Center**, **OFW (Dubai/Singapore/Japan/Nurse Abroad)**, **Sari-Sari Store / Negosyo**, **Corporate Makati/BGC**, and **Public/Healthcare**—each with salary tiers, stress impacts, and promotion actions.
   - **Hustles & Risks**: Launch **Live Online Selling**, buy **6/58 Lotto** tickets, borrow from **5-6 Lenders** (fast cash, steep interest), join barangay **Fiesta** events, or take commuter/weather gambles.
7. **End of Life & Legacy Ribbon**: Upon reaching old age or zero health, players receive a **Pinoy Life Ribbon** (e.g., *Certified Breadwinner*, *Hustler ng Bayan*, *OFW Hero*, *Lotto Legend*, *Binaon sa Utang*) and save their life summary permanently to their Cloud Legacy Archive.

### Visual Identity & Theme

- **Aesthetic Direction**: **Modern Vibrant Pinoy**—bright, sunlit editorial warmth inspired by Manila golden hour, modern Filipino packaging, and hand-painted jeepney accent stripes—never generic flat gray or heavy clutter.
- **Color Palette & Mood** (Material 3 Light & Dark support, warm daylight default):
  - **Canvas / Background**: Warm Sampaguita Cream (`#FFF9F0`) with subtle sunlit card surfaces (`#FFFFFF`) and warm sand containers (`#F6EDE0`).
  - **Primary Accent**: Jeepney Crimson Red (`#C82333`) for primary actions, age-up button, and bold highlights.
  - **Secondary Accent**: Manila Sun Gold (`#F5A623`) for peso milestones, promotions, ribbons, and AI surprise badges.
  - **Tertiary Accent**: Fiesta Royal Blue & Tropical Teal (`#1A4B8C` / `#0E8A7D`) for education, career badges, and positive cashflow indicators.
  - **Semantic Status**: Emerald Green (`#1E8E3E`) for income/gains, Crimson (`#D93025`) for unpaid bills/5-6 debt/warnings, Amber (`#E37400`) for mid-range stats.
- **Typography & Hierarchy**:
  - **Display & Headings**: Bundled **Fredoka** (friendly, expressive rounded warmth for character name, age badges, event headlines, and ribbons).
  - **Body & Story Log**: Bundled **Plus Jakarta Sans** (crisp, highly legible Taglish event storytelling and choice buttons).
  - **Financial Figures & Bills**: Bundled **JetBrains Mono** (tabular alignment for `₱` cash balances, itemized monthly Meralco/water bills, and loan interest).
- **Component Styling & Layout**:
  - Edge-to-edge layout (`enableEdgeToEdge()`) with safe status bar and navigation bar insets.
  - Generous 8dp-grid spacing, `20.dp`–`24.dp` rounded cards with subtle tinted borders and M3 `tonalElevation`, and minimum `48.dp` touch targets on every button and choice row.
  - Adaptive width constraint (`widthIn(max = 640.dp)`) so the BitLife log and modals stay comfortable on phones, foldables, and tablets.
  - Custom generated static illustrations bundled in app drawables: a vibrant Manila jeepney/sunset welcome banner, a character header backdrop, and a custom adaptive launcher icon.

### Interactive Feedback & Motion

- **Spring Stat Animations**: Stat progress bars smoothly animate (`animateFloatAsState` with gentle spring) and briefly pulse green/red with floating delta chips (`+10 Talino`, `-₱4,500 Meralco`) after every choice or year advance.
- **Staggered Log Reveals**: New year entries slide into the top/bottom of the chronological log with smooth auto-scroll to the latest year.
- **AI Loading & Transparent Error States**: When generating an AI surprise event, an animated *"Nag-iisip ng plot twist..."* Taglish card appears; if offline or if an AI error occurs, a clear retry banner surfaces (plus the option to keep playing via the handcrafted event deck without blocking gameplay).
- **Empty States**: Friendly illustrated prompts on first launch ("Wala pang buhay — simulan ang kwento mo!") and empty Legacy Archive.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Hybrid Story Engine (Handcrafted Core + Live AI Surprise Twists)**
  - *Chosen Approach*: Pair a deep, deterministic Pinoy simulation engine (covering bills, education gates, PRC board exams, career promotions, and 50+ handcrafted cultural milestones) with **Firebase AI Logic** (`gemini-4-hydrogen` with `ThinkingLevel.LOW` and automatic failover to `gemini-3.5-flash-lite` with `ThinkingLevel.MINIMAL`) using strict structured JSON (`responseSchema`) to generate dynamic Taglish surprise events that react to the player's actual job, debt, city, and family status.
  - *Why*: Purely scripted games repeat after 2–3 runs, while purely AI-driven games feel slow if every tap waits on the network. Hybrid gameplay keeps year-to-year tapping snappy while delivering fresh, hilarious, hyper-personalized Pinoy twists every few years or on demand.
  - *Alternatives Considered*: Offline-only static deck (less replayable) or AI on every single action (too slow for BitLife's rapid pacing).

- **Decision 2 — Realistic Annualized Monthly Bills & Cashflow Model**
  - *Chosen Approach*: Players see and customize **monthly** Philippine peso expenses (Meralco, water, Wi-Fi, rent/housing, family *padala*, 5-6 debt repayment) alongside monthly salary. Aging up settles the full year's net balance—and if cash goes negative or bills are skipped, players face authentic consequences: *"Naputulan ng Meralco!"* (electricity cut -> Happiness/Health drop), late penalties, or forced 5-6 borrowing.
  - *Why*: Makes paying bills an active strategic lever (living *tipid* vs. upgrading to aircon/condo vs. supporting parents) rather than passive background text.

- **Decision 3 — Cloud Persistence with Google Sign-In (Firestore)**
  - *Chosen Approach*: Use **Firebase Firestore** (with the provisioned named database ID and strict per-user security rules verified via local emulator tests) plus **Google Sign-In via Jetpack Credential Manager** (`GetSignInWithGoogleOption`). Auto-save active character snapshots after every year/action and store completed lives in a per-user Legacy Archive.
  - *Why*: Protects multi-hour life runs across devices and reinstalls while enforcing zero-trust per-user data isolation.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     Android App (Jetpack Compose M3)                    │
│                                                                         │
│  ┌──────────────────────┐        ┌───────────────────────────────────┐  │
│  │  Auth Gate (Google   │───────▶│      Main Game Shell (key=uid)    │  │
│  │  Credential Manager) │        │  • Life Hub / New Life Creator    │  │
│  └──────────────────────┘        │  • BitLife Story Feed & +1 Year   │  │
│                                  │  • Bills & Bank ("Bayarin")       │  │
│                                  │  • Career, Education & Hustles    │  │
│                                  │  • Pamilya & Legacy Graveyard     │  │
│                                  └────────────────┬──────────────────┘  │
│                                                   │ StateFlow / Events  │
│                                                   ▼                     │
│  ┌───────────────────────────────────────────────────────────────────┐  │
│  │                    GameViewModel (MVVM)                           │  │
│  │  • Manages active LifeState, modal Queue, AI Loading/Error state  │  │
│  │  • Coordinates Simulation Engine + AI Twist + Auto-Cloud Save     │  │
│  └───────────┬──────────────────────────┬─────────────────────┬──────┘  │
│              │                          │                     │         │
│              ▼                          ▼                     ▼         │
│  ┌─────────────────────┐  ┌─────────────────────────┐  ┌─────────────┐  │
│  │ Pinoy Life Engine   │  │ AI Twist Repository     │  │ Cloud Save  │  │
│  │ • Age-up & Bills    │  │ • Firebase AI Logic     │  │ Repository  │  │
│  │ • Career/Edu/Exams  │  │ • Primary:              │  │ • Firestore │  │
│  │ • Hustles & 5-6     │  │   gemini-4-hydrogen     │  │   Named DB  │  │
│  │ • Handcrafted Deck  │  │ • Fallback:             │  │ • Auto-save │  │
│  └─────────────────────┘  │   gemini-3.5-flash-lite │  │ • Legacy    │  │
│                           │ • Structured JSON       │  │   Archive   │  │
│                           └───────────┬─────────────┘  └──────┬──────┘  │
└───────────────────────────────────────┼───────────────────────┼─────────┘
                                        │ App Check             │ Auth UID
                                        ▼                       ▼
                      ┌──────────────────────────┐  ┌────────────────────┐
                      │ Firebase AI Logic Backend│  │ Firebase Firestore │
                      │ (Gemini Structured JSON) │  │ /users/{uid}/...   │
                      └──────────────────────────┘  └────────────────────┘
```

### Data Model & State

- **Active Life Document (`/users/{userId}/lives/{lifeId}`)**:
  - Character identity (`name`, `hometown`, `familyTier`, `age`, `isAlive`, `lifeStage`).
  - 5 core stats (`health`, `happiness`, `smarts`, `looks`, `familyTies`, each clamped `0..100`).
  - Finances (`cashPesos`, `debt56Pesos`, `monthlySalaryPesos`, `unpaidBillsPesos`, `powerCutActive`).
  - Monthly Bill Config (`housingTier`, `electricTier`, `waterPesos`, `wifiTier`, `padalaTier`).
  - Progression (`educationLevel`, `degree`, `hasPrcLicense`, `hasTesdaCert`, `careerId`, `careerTitle`, `careerYears`, `isOfw`, `hasSariSariStore`, `sariSariLevel`).
  - Relationships (`parentsAlive`, `partnerName`, `childrenCount`, `utangNaLoobLevel`).
  - Recent chronological journal log (`journalEntries`: capped rolling list of structured year entries) + server timestamps (`createdAt`, `updatedAt`).
- **Completed Legacy Document (`/users/{userId}/legacies/{legacyId}`)**:
  - Final snapshot of finished lives (`name`, `hometown`, `finalAge`, `finalNetWorthPesos`, `highestCareer`, `ribbonTitle`, `causeOfDeath`, `highlights`, `createdAt`) for the Graveyard/Legacy screen.
- **Structured AI Surprise Event Model (JSON Schema)**:
  - `title`, `category` (`FAMILY`, `WORK`, `BILLS`, `HUSTLE`, `CULTURE`, `DISASTER`), `storyTaglish`, and 2–3 `choices` each specifying `label`, `outcomeTaglish`, `cashDeltaPesos`, `healthDelta`, `happinessDelta`, `smartsDelta`, `looksDelta`, `familyDelta`, and `debtDeltaPesos`.

### Interactive Component & State Mapping

- **Auth Gate (`AuthScreen`)**: Launches silent `GetGoogleIdOption` check on start; displays branded Taglish welcome and interactive `GetSignInWithGoogleOption` button with cancellation handling and loading state.
- **Life Hub & Creator (`LifeHubSheet` / `NewLifeDialog`)**: Reads live Firestore snapshots of active lives and past legacies; validates character name (1–30 chars), picks hometown & starting tier, initializes a new `LifeState`, and persists to Firestore.
- **BitLife Main Feed (`LifeScreen`)**:
  - Tapping **"+1 Taon"** runs the simulation tick (salary accrual, 12-month bill settlement, 5-6 interest, career XP, aging effects, unpaid-bill disconnection checks), appends a journal entry, triggers either a milestone/handcrafted event or an AI Surprise Twist, and auto-saves to Firestore.
  - Tapping **"Plot Twist (AI)"** streams a live structured JSON Taglish scenario from `Firebase.ai` based on the character's exact live state and presents the interactive choice sheet.
- **Bills & Bank Tab (`BillsTab`)**: Interactive selectors to upgrade/downgrade housing, electricity (electric fan vs. inverter aircon), Wi-Fi, and family *padala*; one-tap **"Bayaran Lahat"** button to clear overdue bills & restore power; **"5-6 Loan"** borrow/repay controls with clear interest warnings.
- **Career & Education Tab (`CareerEduTab`)**: Context-aware actions by age—school study/extra-curriculars, State U entrance roll, TESDA enrollment, college degree selection, PRC Board Exam attempt, job board applications (BPO, OFW, Corporate, Public), work harder / ask for raise, and Sari-Sari Store capital upgrades.
- **Pamilya & Hustles Tabs (`FamilyTab`, `HustleTab`)**: Spend time with family, send extra *padala*, host barangay *fiesta*, launch live online selling sessions, play 6/58 Lotto, or invest in health/looks (*gym*, *check-up*, *ukay-ukay* makeover).

### Key Sequences & Integrations

1. **App Check & Firebase Startup**: Configure `configureAppCheck(this, intent)` in `MainActivity.onCreate()` prior to Compose rendering so all `Firebase.ai` calls pass attestation cleanly in debug and release builds.
2. **AI Structured Event Stream**: Collect `generateContentStream()` chunks from `gemini-4-hydrogen` (`ThinkingLevel.LOW`, `maxOutputTokens = 4096`, `responseMimeType = "application/json"`, `responseSchema = pinoyEventSchema`) with a 25s primary timeout and automatic 35s failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`). Parse raw JSON directly into a `LifeEvent` card; surface clear UI error/retry states on failure without faking AI responses.
3. **Zero-Trust Firestore Rules & Verification**: Scope all documents under `/users/{userId}/lives/{lifeId}` and `/users/{userId}/legacies/{legacyId}` with strict ownership, type, bounds, and server-timestamp checks verified locally via `firestore.test.js` against the Firestore emulator before deploying rules.
