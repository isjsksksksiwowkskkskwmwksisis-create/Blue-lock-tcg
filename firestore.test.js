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
const EVE_UID = "eve_spectator_99";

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

function validOnlineProfile(uid, pastDate, overrides = {}) {
  return {
    userId: uid,
    displayName: "Yoichi Isagi",
    blueLockRank: 299,
    rating: 1000,
    wins: 0,
    losses: 0,
    goalsScored: 0,
    squadAvgOvr: 84,
    deckCardIds: STARTER_DECK,
    publicListing: true,
    createdAt: pastDate,
    updatedAt: pastDate,
    ...overrides,
  };
}

function validWaitingMatch(hostUid, pastDate, overrides = {}) {
  return {
    hostUid,
    hostName: "Yoichi Isagi",
    hostDeckCardIds: STARTER_DECK,
    memberUids: [hostUid],
    status: "waiting",
    turnUid: hostUid,
    turnNumber: 1,
    hostPoints: 0,
    guestPoints: 0,
    hostActiveCardId: "isagi_11",
    hostActiveHp: 110,
    hostActiveMaxHp: 110,
    hostActiveEnergy: 0,
    hostActiveIndex: 0,
    guestActiveHp: 0,
    guestActiveMaxHp: 0,
    guestActiveEnergy: 0,
    guestActiveIndex: 0,
    lastActionMessage: "Waiting for a challenger...",
    createdAt: pastDate,
    updatedAt: pastDate,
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

test("Unauthenticated users cannot read or write online profiles or matches", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("online_profiles").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("online_profiles")
      .where("publicListing", "==", true)
      .limit(50)
      .get()
  );
  await assertFails(
    unauthDb
      .collection("online_profiles")
      .doc(ALICE_UID)
      .set(validOnlineProfile(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("online_matches").where("status", "==", "waiting").get()
  );
  await assertFails(
    unauthDb
      .collection("online_matches")
      .doc("match_01")
      .set(validWaitingMatch(ALICE_UID, past))
  );
});

test("OnlineProfile CRUD, leaderboard query alignment, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const aliceRef = aliceDb.collection("online_profiles").doc(ALICE_UID);

  // Reject future timestamp
  await assertFails(
    aliceRef.set(validOnlineProfile(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Reject shadow/PII field injection
  await assertFails(
    aliceRef.set({
      ...validOnlineProfile(ALICE_UID, created),
      email: "leak@example.com",
    })
  );

  // Reject @DocumentId "id" key inside payload
  await assertFails(
    aliceRef.set({
      id: ALICE_UID,
      ...validOnlineProfile(ALICE_UID, created),
    })
  );

  // Reject oversized deck
  await assertFails(
    aliceRef.set(
      validOnlineProfile(ALICE_UID, created, {
        deckCardIds: [...STARTER_DECK, "barou_13"],
      })
    )
  );

  // Valid create succeeds
  await assertSucceeds(aliceRef.set(validOnlineProfile(ALICE_UID, created)));

  // Action: Sync squad snapshot succeeds
  await assertSucceeds(
    aliceRef.update({
      displayName: "Isagi #11",
      blueLockRank: 150,
      squadAvgOvr: 92,
      deckCardIds: [...STARTER_DECK].reverse(),
      publicListing: true,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Action: Record online match outcome succeeds
  await assertSucceeds(
    aliceRef.update({
      rating: 1025,
      wins: 1,
      losses: 0,
      goalsScored: 3,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Immutable field mutation denied
  await assertFails(
    aliceRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user write denied
  await assertFails(
    bobDb.collection("online_profiles").doc(ALICE_UID).update({
      rating: 9999,
      wins: 500,
      losses: 0,
      goalsScored: 1500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered leaderboard query succeeds; unfiltered list fails
  await assertSucceeds(
    bobDb
      .collection("online_profiles")
      .where("publicListing", "==", true)
      .limit(50)
      .get()
  );
  await assertFails(bobDb.collection("online_profiles").get());

  // Non-public profile cannot be read by another user
  await assertSucceeds(
    aliceRef.update({
      displayName: "Isagi #11",
      blueLockRank: 150,
      squadAvgOvr: 92,
      deckCardIds: STARTER_DECK,
      publicListing: false,
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertFails(bobDb.collection("online_profiles").doc(ALICE_UID).get());
});

test("OnlineMatch full lifecycle: create, join, turns, finish, terminal lock, and cross-user guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const matchId = "match_pvp_101";

  const aliceMatchRef = aliceDb.collection("online_matches").doc(matchId);
  const bobMatchRef = bobDb.collection("online_matches").doc(matchId);
  const eveMatchRef = eveDb.collection("online_matches").doc(matchId);

  // Reject creating match with extra @DocumentId "id" or spoofed hostUid
  await assertFails(
    aliceDb
      .collection("online_matches")
      .doc("bad_id")
      .set({ id: "bad_id", ...validWaitingMatch(ALICE_UID, created) })
  );
  await assertFails(
    aliceDb
      .collection("online_matches")
      .doc("bad_host")
      .set(validWaitingMatch(BOB_UID, created))
  );

  // Alice creates waiting lobby
  await assertSucceeds(aliceMatchRef.set(validWaitingMatch(ALICE_UID, created)));

  // Kotlin aligned queries succeed; unfiltered list fails
  await assertSucceeds(
    bobDb
      .collection("online_matches")
      .where("status", "==", "waiting")
      .limit(25)
      .get()
  );
  await assertSucceeds(
    aliceDb
      .collection("online_matches")
      .where("memberUids", "array-contains", ALICE_UID)
      .limit(20)
      .get()
  );
  await assertFails(bobDb.collection("online_matches").get());

  // Host cannot join own match
  await assertFails(
    aliceMatchRef.update({
      guestUid: ALICE_UID,
      guestName: "Self",
      guestDeckCardIds: STARTER_DECK,
      memberUids: [ALICE_UID, ALICE_UID],
      status: "active",
      guestActiveCardId: "bachira_8",
      guestActiveHp: 110,
      guestActiveMaxHp: 110,
      guestActiveEnergy: 0,
      guestActiveIndex: 0,
      lastActionMessage: "Illegal self join",
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Bob joins waiting match
  await assertSucceeds(
    bobMatchRef.update({
      guestUid: BOB_UID,
      guestName: "Rin Itoshi",
      guestDeckCardIds: STARTER_DECK,
      memberUids: [ALICE_UID, BOB_UID],
      status: "active",
      guestActiveCardId: "rin_10",
      guestActiveHp: 120,
      guestActiveMaxHp: 120,
      guestActiveEnergy: 0,
      guestActiveIndex: 0,
      lastActionMessage: "Rin Itoshi joined! Alice to move.",
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Spectator Eve cannot read or write active match
  await assertFails(eveMatchRef.get());
  await assertFails(
    eveMatchRef.update({
      status: "finished",
      winnerUid: EVE_UID,
      lastActionMessage: "Hijack",
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Cannot move out of turn (Bob tries on Alice's turn)
  await assertFails(
    bobMatchRef.update({
      status: "active",
      turnUid: ALICE_UID,
      turnNumber: 2,
      hostActiveHp: 10,
      lastActionMessage: "Illegal out of turn attack",
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Alice plays Turn 1 -> passes turn to Bob
  await assertSucceeds(
    aliceMatchRef.update({
      status: "active",
      turnUid: BOB_UID,
      turnNumber: 2,
      hostPoints: 0,
      guestPoints: 0,
      hostActiveCardId: "isagi_11",
      hostActiveHp: 110,
      hostActiveMaxHp: 110,
      hostActiveEnergy: 1,
      hostActiveIndex: 0,
      guestActiveCardId: "rin_10",
      guestActiveHp: 80,
      guestActiveMaxHp: 120,
      guestActiveEnergy: 0,
      guestActiveIndex: 0,
      lastActionMessage: "Isagi struck for 40 DMG!",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Bob cannot delete an active match
  await assertFails(bobMatchRef.delete());
  await assertFails(aliceMatchRef.delete());

  // Bob plays Turn 2 -> wins match
  await assertSucceeds(
    bobMatchRef.update({
      status: "finished",
      turnUid: BOB_UID,
      turnNumber: 3,
      hostPoints: 0,
      guestPoints: 3,
      winnerUid: BOB_UID,
      hostActiveCardId: "isagi_11",
      hostActiveHp: 0,
      hostActiveMaxHp: 110,
      hostActiveEnergy: 1,
      hostActiveIndex: 0,
      guestActiveCardId: "rin_10",
      guestActiveHp: 80,
      guestActiveMaxHp: 120,
      guestActiveEnergy: 1,
      guestActiveIndex: 0,
      lastActionMessage: "GOAL!! Rin Itoshi wins!",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Terminal state lock: no updates allowed after finished
  await assertFails(
    aliceMatchRef.update({
      status: "active",
      turnUid: ALICE_UID,
      turnNumber: 4,
      lastActionMessage: "Reopen",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobMatchRef.update({
      status: "finished",
      winnerUid: ALICE_UID,
      lastActionMessage: "Change winner",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Host can cancel/delete own waiting lobby", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const matchRef = aliceDb.collection("online_matches").doc("lobby_cancel_1");

  await assertSucceeds(matchRef.set(validWaitingMatch(ALICE_UID, created)));
  await assertFails(bobDb.collection("online_matches").doc("lobby_cancel_1").delete());
  await assertSucceeds(matchRef.delete());
});
