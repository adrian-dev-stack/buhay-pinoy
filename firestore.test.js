const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pinoy_123";
const BOB_UID = "bob_pinoy_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validLifePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    characterName: "Juan Dela Cruz",
    gender: "MALE",
    hometown: "Metro Manila",
    familyTier: "WORKING_CLASS",
    age: 6,
    alive: true,
    health: 85,
    happiness: 80,
    smarts: 70,
    looks: 65,
    familyTies: 90,
    cashPesos: 500,
    debt56Pesos: 0,
    unpaidBillsPesos: 0,
    powerCutActive: false,
    housingTier: "PARENTS_HOUSE",
    electricTier: "ELECTRIC_FAN",
    wifiTier: "PREPAID_DATA",
    padalaTier: "NONE",
    educationLevel: "ELEMENTARY",
    schoolType: "PUBLIC",
    degree: "NONE",
    prcLicensed: false,
    tesdaCertified: false,
    careerId: "STUDENT",
    careerTitle: "Grade School Student",
    monthlySalaryPesos: 0,
    careerYears: 0,
    workingAbroad: false,
    sariSariLevel: 0,
    partnerName: "",
    childrenCount: 0,
    parentsAlive: true,
    causeOfDeath: "",
    journalEntries: ["6|LIFE|Ipinanganak ka sa Metro Manila! Simula na ng Buhay Pinoy."],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validLegacyPayload(uid, overrides = {}) {
  return {
    userId: uid,
    characterName: "Maria Santos",
    hometown: "Cebu City",
    finalAge: 84,
    netWorthPesos: 2450000,
    highestCareer: "Senior OFW Nurse",
    ribbonTitle: "Bayani ng Pamilya",
    ribbonSubtitle: "Nagpadala buwan-buwan at nagpatayo ng bahay sa probinsya.",
    causeOfDeath: "Mapayapang pumanaw sa katandaan.",
    highlights: ["Passed PRC Nursing Board Exam", "Nag-OFW sa Singapore"],
    createdAt: new Date(Date.now() - 2000),
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write lives or legacies", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("lives").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lives")
      .doc("life_1")
      .set(validLifePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("legacies")
      .doc("leg_1")
      .set(validLegacyPayload(ALICE_UID))
  );
});

test("Owner can create, list, partially update, and end a SavedLife", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const lifeRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("lives")
    .doc("life_1");

  await assertSucceeds(lifeRef.set(validLifePayload(ALICE_UID)));

  // Mirror Kotlin subcollection list query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lives").get()
  );

  // Mirror Kotlin partial update on age-up / bill payment
  await assertSucceeds(
    lifeRef.update({
      age: 22,
      cashPesos: 18500,
      careerId: "BPO_AGENT",
      careerTitle: "Call Center Agent",
      monthlySalaryPesos: 24000,
      journalEntries: [
        "6|LIFE|Ipinanganak ka sa Metro Manila!",
        "22|WORK|Na-hire ka sa BPO! Graveyard shift pero malaki ang night diff.",
      ],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // End life (alive: true -> false) succeeds
  await assertSucceeds(
    lifeRef.update({
      alive: false,
      causeOfDeath: "Mapayapang pumanaw sa edad na 82.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: subsequent update after alive == false MUST FAIL
  await assertFails(
    lifeRef.update({
      cashPesos: 9999999,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Rejects shadow fields, @DocumentId id injection, immutable changes, future timestamps, and out-of-range stats", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const livesCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("lives");

  // Extra id field rejected
  await assertFails(
    livesCol.doc("life_id_inject").set(validLifePayload(ALICE_UID, { id: "life_id_inject" }))
  );

  // Ghost field rejected
  await assertFails(
    livesCol.doc("life_ghost").set(validLifePayload(ALICE_UID, { isAdmin: true }))
  );

  // Out-of-bounds stat rejected
  await assertFails(
    livesCol.doc("life_stat").set(validLifePayload(ALICE_UID, { health: 150 }))
  );

  // Future timestamp rejected
  await assertFails(
    livesCol
      .doc("life_future")
      .set(validLifePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Immutable createdAt mutation rejected
  await assertSucceeds(livesCol.doc("life_ok").set(validLifePayload(ALICE_UID)));
  await assertFails(
    livesCol.doc("life_ok").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's lives and legacies", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lives")
      .doc("life_alice")
      .set(validLifePayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("legacies")
      .doc("leg_alice")
      .set(validLegacyPayload(ALICE_UID))
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("lives").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lives")
      .doc("life_alice")
      .update({ cashPesos: 0, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("legacies").get()
  );
});

test("Owner can create, list, delete legacies, and legacies are immutable against update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const legRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("legacies")
    .doc("leg_1");

  await assertSucceeds(legRef.set(validLegacyPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("legacies").get()
  );
  await assertFails(legRef.update({ netWorthPesos: 99999999 }));
  await assertSucceeds(legRef.delete());
});
