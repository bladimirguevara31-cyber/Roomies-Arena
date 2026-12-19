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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validFighterPayload(ts) {
  return {
    name: "Dante \"Relámpago\"",
    team: "TEAM ROOMIES",
    archetype: "Francotirador",
    drawableResName: "img_fighter_dante_1797427269592",
    filterMode: "BW_EDITORIAL",
    xp: 320,
    level: 4,
    wins: 3,
    losses: 1,
    currentStreak: 2,
    bestStreak: 2,
    totalPointsScored: 39,
    pointsOf1: 15,
    pointsOf2: 12,
    totalFouls: 3,
    pointsDifferential: 11,
    triplesMade: 9,
    knockoutWins: 1,
    earnedBadgeIds: "gym_san_agustin",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validGymPayload(ts) {
  return {
    name: "Gimnasio San Agustín - Hornos de Cal",
    badgeName: "Medalla Hornos de Cal",
    badgeCode: "CAL",
    accentColorHex: 0xFF2563EB,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBattlePayload(ts) {
  return {
    gymId: "gym_san_agustin",
    gymName: "Gimnasio San Agustín - Hornos de Cal",
    gameMode: "1VS1",
    player1Id: "fighter_dante",
    player1Name: "Dante",
    player1Team: "TEAM ROOMIES",
    player2Id: "fighter_morro",
    player2Name: "Morro",
    player2Team: "TEAM CALLE",
    winnerId: "fighter_dante",
    winnerName: "Dante",
    winnerTeam: "TEAM ROOMIES",
    hpLimit: 11,
    winnerRemainingHp: 4,
    player1Fouls: 1,
    player2Fouls: 2,
    battleLogSummary: "> [Dante] K.O. con tiro de 2 pts.",
    playerStats: [
      {
        playerId: "fighter_dante",
        playerName: "Dante",
        team: "TEAM ROOMIES",
        pts1: 5,
        pts2: 3,
        totalPts: 11,
        fouls: 1,
        plusMinus: 4,
        won: true,
      },
    ],
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user cannot read or write any Roomies Arena collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("fighters").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("fighters")
      .doc("fighter_dante")
      .set(validFighterPayload(ts))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("gyms").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("battles").get());
});

test("Owner can create, read, list, and partially update fighters", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("fighters");

  await assertSucceeds(col.doc("fighter_dante").set(validFighterPayload(created)));
  await assertSucceeds(col.doc("fighter_dante").get());
  await assertSucceeds(col.get());

  await assertSucceeds(
    col.doc("fighter_dante").update({
      xp: 470,
      level: 5,
      wins: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    col.doc("fighter_dante").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow extra field (including @DocumentId 'id')
  await assertFails(
    col.doc("fighter_extra").set({
      ...validFighterPayload(created),
      id: "fighter_extra",
    })
  );

  // Reject future timestamp
  await assertFails(
    col.doc("fighter_future").set(validFighterPayload(new Date(Date.now() + 60000)))
  );

  // Reject oversized name
  await assertFails(
    col.doc("fighter_long").set({
      ...validFighterPayload(created),
      name: "A".repeat(120),
    })
  );
});

test("Cross-user access is strictly denied across all subcollections", async () => {
  const ts = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("fighters")
      .doc("fighter_vega")
      .set(validFighterPayload(ts));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("gyms")
      .doc("gym_el_valle")
      .set(validGymPayload(ts));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("battles")
      .doc("battle_1")
      .set(validBattlePayload(ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("fighters").doc("fighter_vega").get()
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("fighters").get());
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("fighters")
      .doc("fighter_vega")
      .update({ xp: 999, updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("gyms").doc("gym_el_valle").delete()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("battles").doc("battle_1").get()
  );
});

test("Owner can manage gyms, battles, tournament config, and tournament matches", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(userRef.collection("gyms").doc("gym_san_agustin").set(validGymPayload(ts)));
  await assertSucceeds(userRef.collection("gyms").get());

  await assertSucceeds(userRef.collection("battles").doc("battle_1").set(validBattlePayload(ts)));
  await assertSucceeds(
    userRef.collection("battles").doc("battle_1").update({
      badgeAwardedId: "gym_san_agustin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject mutating battle winner
  await assertFails(
    userRef.collection("battles").doc("battle_1").update({
      winnerId: "fighter_morro",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    userRef.collection("tournament").doc("config").set({
      format: "KING_OF_COURT",
      roomiesRosterIds: ["fighter_dante", "fighter_kairo"],
      calleRosterIds: ["fighter_vega", "fighter_morro"],
      roomiesWins: 0,
      calleWins: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(userRef.collection("tournament").get());

  await assertSucceeds(
    userRef.collection("tournamentMatches").doc("tm_kotc_1").set({
      format: "KING_OF_COURT",
      roundName: "Rey de Cancha • Duelo #1",
      roundOrder: 1,
      player1Id: "fighter_dante",
      player2Id: "fighter_vega",
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(userRef.collection("tournamentMatches").get());
  await assertSucceeds(
    userRef.collection("tournamentMatches").doc("tm_kotc_1").update({
      winnerId: "fighter_dante",
      scoreSummary: "11-7",
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid document ID with spaces/symbols
  await assertFails(
    userRef.collection("gyms").doc("bad id!").set(validGymPayload(ts))
  );
});
