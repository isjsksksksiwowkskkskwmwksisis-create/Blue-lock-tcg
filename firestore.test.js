const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_egoist_11";
const BOB_UID = "bob_rival_1";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const STARTER_DECK = [
  "isagi_11",
  "bachira_8",
  "chigiri_44",
  "kunigami_50",
  "raichi_22",
  "gagamaru_99",
  "niko_82",
  "zantetsu_21",
];

function validProfilePayload(uid, pastDate) {
  return {
    userId: uid,
    displayName: "Yoichi Isagi",
    blueLockRank: 299,
    egoPoints: 150,
    wins: 0,
    losses: 0,
    goalsScored: 0,
    activeDeckIds: STARTER_DECK,
    unlockedCardIds: STARTER_DECK,
    createdAt: pastDate,
    updatedAt: pastDate,
  };
}

function validMatchPayload(pastDate) {
  return {
    rivalId: "stratum_z",
    rivalName: "Team V Stratum",
    playerScore: 3,
    rivalScore: 1,
    won: true,
    mvpCardId: "isagi_11",
    egoPointsEarned: 180,
    rankDelta: -25,
    createdAt: pastDate,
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

test("Unauthenticated user cannot read or write profiles or matches", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("matches").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("matches")
      .doc("match_1")
      .set(validMatchPayload(past))
  );
});

test("Owner can create and perform allowed partial updates on PlayerProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());

  // Action: Update Active Deck
  const updatedDeck = [...STARTER_DECK].reverse();
  await assertSucceeds(
    profileRef.update({
      activeDeckIds: updatedDeck,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: Unlock Card / Open Pack (multiple cards)
  await assertSucceeds(
    profileRef.update({
      egoPoints: 50,
      unlockedCardIds: [...STARTER_DECK, "barou_13", "bl_016", "bl_017", "bl_018", "bl_019"],
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Action: Claim Ego Points
  await assertSucceeds(
    profileRef.update({
      egoPoints: 250,
      updatedAt: new Date(Date.now() - 850),
    })
  );

  // Action: Record Match Progression
  await assertSucceeds(
    profileRef.update({
      blueLockRank: 274,
      egoPoints: 230,
      wins: 1,
      losses: 0,
      goalsScored: 3,
      updatedAt: new Date(Date.now() - 800),
    })
  );
});

test("Profile rejects invalid deck size, out-of-bounds rank, future timestamp, and shadow fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Future timestamp rejected
  await assertFails(
    profileRef.set(validProfilePayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Invalid rank rejected
  const badRank = validProfilePayload(ALICE_UID, created);
  badRank.blueLockRank = 0;
  await assertFails(profileRef.set(badRank));

  // Invalid deck size rejected
  const badDeck = validProfilePayload(ALICE_UID, created);
  badDeck.activeDeckIds = ["isagi_11", "bachira_8"];
  await assertFails(profileRef.set(badDeck));

  // Shadow/extra field rejected
  const shadow = { ...validProfilePayload(ALICE_UID, created), isAdmin: true };
  await assertFails(profileRef.set(shadow));

  // Create valid profile then test immutable field lock
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID, created)));
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    profileRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user access to profile and matches is denied", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, created));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("matches")
      .doc("m_1")
      .set(validMatchPayload(created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("matches").get());
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("matches")
      .doc("m_2")
      .set(validMatchPayload(created))
  );
});

test("Owner can create and query MatchRecord subcollection; @DocumentId id key rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const matchesRef = aliceDb.collection("users").doc(ALICE_UID).collection("matches");

  // Empty collection list succeeds
  await assertSucceeds(matchesRef.orderBy("createdAt", "desc").limit(20).get());

  // Valid create succeeds
  await assertSucceeds(matchesRef.doc("match_001").set(validMatchPayload(created)));

  // Extra "id" key fails (@DocumentId parity)
  await assertFails(
    matchesRef.doc("match_002").set({
      id: "match_002",
      ...validMatchPayload(created),
    })
  );

  // Ordered query succeeds
  await assertSucceeds(matchesRef.orderBy("createdAt", "desc").limit(20).get());

  // Match updates are immutable
  await assertFails(matchesRef.doc("match_001").update({ playerScore: 10 }));

  // Owner delete succeeds
  await assertSucceeds(matchesRef.doc("match_001").delete());
});
