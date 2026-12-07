const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validDeckIds() {
  const ids = [];
  for (let i = 0; i < 10; i++) ids.push(`stash_exotic_blue_zushi`);
  for (let i = 0; i < 40; i++) ids.push(`sesh_lighter_common`);
  return ids;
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

test("Unauthenticated user: denied across saves, decks, onlineMatches, and roomCodes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("saves").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1").set({
      userId: ALICE_UID,
      slotId: "slot_1",
      slotName: "Rogue",
      terpTokens: 300,
      streetCred: 0,
      packsOpened: 0,
      matchesPlayed: 0,
      matchesWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(unauthDb.collection("onlineMatches").where("publicRoom", "==", true).get());
  await assertFails(unauthDb.collection("roomCodes").doc("AB12CD").get());
});

test("Account root & multi-slot Cloud Save Files: CRUD, Street Cred bounds, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      activeSlotId: "slot_1",
      displayName: "TerpWizard",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1").set({
      userId: ALICE_UID,
      slotId: "slot_1",
      slotName: "Main Career",
      terpTokens: 300,
      streetCred: 0,
      packsOpened: 0,
      matchesPlayed: 0,
      matchesWon: 0,
      glassShopSeed: 1,
      glassShopRefreshEpochMs: 1700000000000,
      glassShopBoughtIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Create a second save slot & switch activeSlotId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_2").set({
      userId: ALICE_UID,
      slotId: "slot_2",
      slotName: "Dab Rush Alt",
      terpTokens: 300,
      streetCred: 0,
      packsOpened: 0,
      matchesPlayed: 0,
      matchesWon: 0,
      glassShopSeed: 7,
      glassShopRefreshEpochMs: 1700000000000,
      glassShopBoughtIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeSlotId: "slot_2",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Update tokens & Street Cred
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1").update({
      slotName: "Grind Career",
      terpTokens: 450,
      streetCred: 420,
      matchesPlayed: 4,
      matchesWon: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner can list saves
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").get()
  );

  // Reject negative streetCred or ghost fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1").update({
      streetCred: -10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1").update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user access
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1").delete());

  // Owner can delete slot_2
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_2").delete()
  );
});

test("Slot-scoped Collection, Decks, and Immutable Matches: validation and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const slotRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1");

  await assertSucceeds(
    slotRef.collection("collection").doc("stash_exotic_blue_zushi").set({
      userId: ALICE_UID,
      cardId: "stash_exotic_blue_zushi",
      quantity: 2,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(slotRef.collection("collection").get());

  await assertSucceeds(
    slotRef.collection("decks").doc("deck_1").set({
      userId: ALICE_UID,
      name: "Exotic Slurper",
      archetypeTag: "Terp Hunter",
      cardIds: validDeckIds(),
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(slotRef.collection("decks").get());

  // Reject non-50 deck
  await assertFails(
    slotRef.collection("decks").doc("deck_bad").set({
      userId: ALICE_UID,
      name: "Short",
      archetypeTag: "Custom",
      cardIds: ["stash_exotic_blue_zushi"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Match record with AI difficulty + Street Cred earned
  await assertSucceeds(
    slotRef.collection("matches").doc("online_room_1").set({
      userId: ALICE_UID,
      mode: "ONLINE_VS",
      aiDifficulty: "CONNOISSEUR",
      player1DeckName: "Exotic Slurper",
      player2DeckName: "Hotbox King",
      player1Score: 280,
      player2Score: 195,
      winnerLabel: "Alice",
      turnsPlayed: 16,
      streetCredEarned: 185,
      createdAt: created,
    })
  );

  // Matches are immutable
  await assertFails(
    slotRef.collection("matches").doc("online_room_1").update({ streetCredEarned: 999 })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc("slot_1").collection("matches").get());
});

test("Online VS Public Quick Match & Private Room Codes: join, moves, heartbeats, terminal lock, anti-scrape", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Host Alice creates Private Room + roomCode in batch
  const privMatchRef = aliceDb.collection("onlineMatches").doc("online_priv_1");
  const codeRef = aliceDb.collection("roomCodes").doc("K7M9P2");
  const batch = aliceDb.batch();
  batch.set(privMatchRef, {
    matchId: "online_priv_1",
    publicRoom: false,
    roomCode: "K7M9P2",
    status: "WAITING",
    turnTimerSec: 45,
    hostUid: ALICE_UID,
    hostName: "Alice",
    hostSlotId: "slot_1",
    hostDeckName: "Slurper",
    hostDeckCardIds: validDeckIds(),
    hostCred: 420,
    guestUid: "",
    guestName: "",
    guestSlotId: "",
    guestDeckName: "",
    guestCred: 0,
    participantUids: [ALICE_UID],
    activeUid: ALICE_UID,
    actionSeq: 0,
    turnNumber: 1,
    player1Score: 0,
    player2Score: 0,
    winnerSlot: "",
    winnerUid: "",
    finishReason: "",
    matchState: { turnNumber: 1 },
    createdAt: created,
    updatedAt: created,
  });
  batch.set(codeRef, {
    roomCode: "K7M9P2",
    matchId: "online_priv_1",
    hostUid: ALICE_UID,
    status: "WAITING",
    turnTimerSec: 45,
    createdAt: created,
    updatedAt: created,
  });
  await assertSucceeds(batch.commit());

  // Charlie CANNOT list private roomCodes or list private WAITING rooms!
  await assertFails(charlieDb.collection("roomCodes").get());
  await assertFails(charlieDb.collection("onlineMatches").where("status", "==", "WAITING").get());
  await assertSucceeds(
    charlieDb.collection("onlineMatches").where("publicRoom", "==", true).where("status", "==", "WAITING").get()
  );

  // Bob looks up code directly via allow get & joins WAITING -> ACTIVE
  await assertSucceeds(bobDb.collection("roomCodes").doc("K7M9P2").get());
  await assertSucceeds(
    bobDb.collection("onlineMatches").doc("online_priv_1").update({
      guestUid: BOB_UID,
      guestName: "Bob",
      guestSlotId: "slot_1",
      guestDeckName: "Bong",
      guestCred: 150,
      participantUids: [ALICE_UID, BOB_UID],
      status: "ACTIVE",
      activeUid: ALICE_UID,
      actionSeq: 1,
      turnNumber: 1,
      matchState: { turnNumber: 1, activePlayer: "PLAYER_1" },
      turnStartedAt: new Date(Date.now() - 5000),
      guestHeartbeatAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Charlie (non-participant) cannot read or update ACTIVE match
  await assertFails(charlieDb.collection("onlineMatches").doc("online_priv_1").get());
  await assertFails(
    charlieDb.collection("onlineMatches").doc("online_priv_1").update({
      hostHeartbeatAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Host Alice sends heartbeat only, Bob sends move (actionSeq + 1)
  await assertSucceeds(
    aliceDb.collection("onlineMatches").doc("online_priv_1").update({
      hostHeartbeatAt: new Date(Date.now() - 3000),
      updatedAt: new Date(Date.now() - 3000),
    })
  );
  // Alice cannot spoof Bob's guestHeartbeatAt in heartbeat-only update
  await assertFails(
    aliceDb.collection("onlineMatches").doc("online_priv_1").update({
      guestHeartbeatAt: new Date(Date.now() - 2500),
      updatedAt: new Date(Date.now() - 2500),
    })
  );

  // Finish match (ACTIVE -> FINISHED)
  await assertSucceeds(
    aliceDb.collection("onlineMatches").doc("online_priv_1").update({
      status: "FINISHED",
      activeUid: BOB_UID,
      actionSeq: 2,
      turnNumber: 12,
      player1Score: 240,
      player2Score: 185,
      winnerSlot: "PLAYER_1",
      winnerUid: ALICE_UID,
      finishReason: "STASH_COMPLETE",
      matchState: { isMatchOver: true },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal lock: cannot mutate after FINISHED
  await assertFails(
    aliceDb.collection("onlineMatches").doc("online_priv_1").update({
      actionSeq: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
