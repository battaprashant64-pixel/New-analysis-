const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_trader_123";
const BOB_UID = "bob_trader_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid) {
  const now = new Date();
  return {
    userId: uid,
    displayName: "Trader Alice",
    email: "alice@example.com",
    planStatus: "trial",
    trialStartedAt: now,
    trialEndsAtMillis: Date.now() + 30 * 24 * 60 * 60 * 1000,
    preferredLanguage: "hinglish",
    analysesCount: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validAnalysisPayload(uid) {
  const now = new Date();
  return {
    userId: uid,
    assetLabel: "NIFTY 50 · 5m",
    patternName: "Bullish Flag Breakout",
    patternCategory: "Bullish Continuation",
    direction5Min: "UP",
    confidencePercent: 78,
    expectedTrendSummary: "Bullish flag breakout indicates upward continuation.",
    whyExplanation: "Price consolidated tightly on declining volume after a sharp impulse move, and the latest 5m candle broke above upper trendline resistance.",
    keyLevelsToWatch: "Support: 24,180 | Breakout Confirmation: 24,225",
    riskWarning: "Educational analysis only. Invalidated if price closes back below 24,180.",
    language: "hinglish",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write user profile or analyses", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("analyses").get());
});

test("Authenticated owner can create own trial profile and read it", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
});

test("User cannot create profile with pro_monthly pre-unlocked or ghost field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID),
      planStatus: "pro_monthly",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID),
      isAdmin: true,
    })
  );
});

test("User cannot reset trialEndsAtMillis or delete profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      trialEndsAtMillis: Date.now() + 999999999,
      updatedAt: new Date(),
    })
  );
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("User can increment analysesCount by 1 and upgrade planStatus to pro_monthly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      analysesCount: 1,
      updatedAt: new Date(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planStatus: "pro_monthly",
      proActivatedAtMillis: Date.now(),
      updatedAt: new Date(),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's profile or analyses", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("analyses").doc("ana_1").set(validAnalysisPayload(ALICE_UID))
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("analyses").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("analyses").doc("ana_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("analyses").doc("ana_1").delete());
});

test("Authenticated owner can create, list, and delete own chart analyses, and invalid direction fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("analyses").doc("ana_1").set(validAnalysisPayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("analyses").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("analyses").doc("ana_bad").set({
      ...validAnalysisPayload(ALICE_UID),
      direction5Min: "SIDEWAYS",
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("analyses").doc("ana_1").delete());
});
