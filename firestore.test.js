const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const EVENT_ID = "bab_1";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "nomertestai9@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_999", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function validConfigPayload(overrides = {}) {
  const now = Date.now();
  return {
    title: "Event Ujian Bab 1: 20 Bug HTML",
    description: "Cari 20 kesalahan kode HTML tanpa petunjuk.",
    prizeText: "Rp 100.000",
    winnerCount: 3,
    status: "OPEN",
    published: true,
    opensAtEpochMillis: now - 60000,
    closesAtEpochMillis: now + 3600000,
    durationMinutes: 30,
    chapterStart: 1,
    chapterEnd: 1,
    roundNumber: 1,
    updatedAt: new Date(now - 1000),
    ...overrides,
  };
}

function validSubmissionPayload(uid, overrides = {}) {
  const now = Date.now();
  return {
    userId: uid,
    eventId: EVENT_ID,
    displayName: "Alice Pratama",
    score: 90,
    fixedCount: 18,
    totalBugs: 20,
    durationSeconds: 185,
    status: "ACTIVE",
    submittedAt: new Date(now - 1000),
    updatedAt: new Date(now - 1000),
    ...overrides,
  };
}

function validContactPayload(uid, overrides = {}) {
  const now = Date.now();
  return {
    userId: uid,
    eventId: EVENT_ID,
    fullName: "Alice Pratama",
    whatsappNumber: "081234567890",
    accountEmail: "alice@example.com",
    createdAt: new Date(now - 1000),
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

test("Unauthenticated users can read published schedule & home_banner only; denied on private/draft data", async () => {
  const adminDb = adminContext().firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(adminDb.collection("event_configs").doc(EVENT_ID).set(validConfigPayload({ published: true })));
  await assertSucceeds(adminDb.collection("event_configs").doc("draft_evt").set(validConfigPayload({ published: false })));
  await assertSucceeds(
    adminDb.collection("app_settings").doc("home_banner").set({
      messages: ["Sudahkah kamu belajar HTML hari ini?", "Waspada penipuan!"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Public schedule & banner reads succeed for Beranda countdown/typewriter without login
  await assertSucceeds(unauthDb.collection("event_configs").where("published", "==", true).get());
  await assertSucceeds(unauthDb.collection("event_configs").doc(EVENT_ID).get());
  await assertSucceeds(unauthDb.collection("app_settings").doc("home_banner").get());

  // Draft event, unfiltered event_configs, submissions, contacts, and banner list/write MUST fail
  await assertFails(unauthDb.collection("event_configs").doc("draft_evt").get());
  await assertFails(unauthDb.collection("event_configs").get());
  await assertFails(unauthDb.collection("app_settings").get());
  await assertFails(
    unauthDb.collection("app_settings").doc("home_banner").set({
      messages: ["Hack"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    unauthDb.collection("events").doc(EVENT_ID).collection("submissions")
      .where("eventId", "==", EVENT_ID)
      .where("status", "==", "ACTIVE")
      .get()
  );
  await assertFails(
    unauthDb.collection("events").doc(EVENT_ID).collection("contacts").doc(ALICE_UID).get()
  );
});

test("Home banner: admin-only writes with strict 5-item & 180-char caps", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = (db) => db.collection("app_settings").doc("home_banner");

  await assertFails(ref(aliceDb).set({ messages: ["Hello"], updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(
    ref(adminDb).set({
      messages: ["1", "2", "3", "4", "5"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // > 5 messages rejected
  await assertFails(
    ref(adminDb).update({
      messages: ["1", "2", "3", "4", "5", "6"],
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // > 180 chars rejected
  await assertFails(
    ref(adminDb).update({
      messages: ["a".repeat(181)],
      updatedAt: new Date(Date.now() - 300),
    })
  );
  // Clearing all messages to revert to app defaults succeeds
  await assertSucceeds(
    ref(adminDb).update({
      messages: [],
      themeMode: "new_year",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  // Switching back to default theme succeeds, invalid theme rejected
  await assertSucceeds(
    ref(adminDb).update({
      themeMode: "default",
      updatedAt: new Date(Date.now() - 150),
    })
  );
  await assertFails(
    ref(adminDb).update({
      themeMode: "halloween",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Event config: verified admin can write; spoofed email & regular users cannot", async () => {
  const adminDb = adminContext().firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(aliceDb.collection("event_configs").doc(EVENT_ID).set(validConfigPayload()));
  await assertFails(spoofDb.collection("event_configs").doc(EVENT_ID).set(validConfigPayload()));

  await assertSucceeds(adminDb.collection("event_configs").doc(EVENT_ID).set(validConfigPayload()));

  // Published query matches Kotlin client
  await assertSucceeds(
    aliceDb.collection("event_configs").where("published", "==", true).get()
  );
  // Unfiltered query by regular user fails
  await assertFails(aliceDb.collection("event_configs").get());
  // Future timestamp rejected
  await assertFails(
    adminDb.collection("event_configs").doc(EVENT_ID).update({
      prizeText: "Rp 200.000",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Invalid chapter range (chapterEnd < chapterStart) rejected
  await assertFails(
    adminDb.collection("event_configs").doc(EVENT_ID).update({
      chapterStart: 5,
      chapterEnd: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Admin can advance roundNumber to 2, invalid roundNumber (0 or 1000) rejected
  await assertSucceeds(
    adminDb.collection("event_configs").doc(EVENT_ID).update({
      roundNumber: 2,
      updatedAt: new Date(Date.now() - 350),
    })
  );
  await assertFails(
    adminDb.collection("event_configs").doc(EVENT_ID).update({
      roundNumber: 0,
      updatedAt: new Date(Date.now() - 320),
    })
  );

  // Deactivated (published: false) event hidden from regular users, visible to admin
  await assertSucceeds(
    adminDb.collection("event_configs").doc(EVENT_ID).update({
      published: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(aliceDb.collection("event_configs").doc(EVENT_ID).get());
  await assertSucceeds(adminDb.collection("event_configs").doc(EVENT_ID).get());
});

test("Atomic exam submission creates paired contact + submission; rejects forged/missing pairs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const eventRef = aliceDb.collection("events").doc(EVENT_ID);

  // Without paired contact document, submission alone must fail (existsAfter)
  await assertFails(
    eventRef.collection("submissions").doc(ALICE_UID).set(validSubmissionPayload(ALICE_UID))
  );

  // Atomic batch write succeeds (matches EventRepository.submitExamResult)
  const batch = aliceDb.batch();
  batch.set(eventRef.collection("contacts").doc(ALICE_UID), validContactPayload(ALICE_UID));
  batch.set(eventRef.collection("submissions").doc(ALICE_UID), validSubmissionPayload(ALICE_UID));
  await assertSucceeds(batch.commit());

  // Duplicate submission / overwrite by participant fails
  await assertFails(
    eventRef.collection("submissions").doc(ALICE_UID).update({
      score: 100,
      fixedCount: 20,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Score mismatch (fixedCount * 5 != score) and extra `@DocumentId` field fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const bobEventRef = bobDb.collection("events").doc(EVENT_ID);
  const badBatch = bobDb.batch();
  badBatch.set(bobEventRef.collection("contacts").doc(BOB_UID), validContactPayload(BOB_UID));
  badBatch.set(
    bobEventRef.collection("submissions").doc(BOB_UID),
    validSubmissionPayload(BOB_UID, { score: 100, fixedCount: 10 })
  );
  await assertFails(badBatch.commit());

  const idPoisonBatch = bobDb.batch();
  idPoisonBatch.set(bobEventRef.collection("contacts").doc(BOB_UID), validContactPayload(BOB_UID));
  idPoisonBatch.set(
    bobEventRef.collection("submissions").doc(BOB_UID),
    validSubmissionPayload(BOB_UID, { id: BOB_UID })
  );
  await assertFails(idPoisonBatch.commit());

  // Same participant can participate once in Round 2 (bab_1_r2) even after completing Round 1 (bab_1)
  const ROUND2_ID = "bab_1_r2";
  const round2Ref = aliceDb.collection("events").doc(ROUND2_ID);
  const round2Batch = aliceDb.batch();
  round2Batch.set(round2Ref.collection("contacts").doc(ALICE_UID), validContactPayload(ALICE_UID, { eventId: ROUND2_ID }));
  round2Batch.set(round2Ref.collection("submissions").doc(ALICE_UID), validSubmissionPayload(ALICE_UID, { eventId: ROUND2_ID }));
  await assertSucceeds(round2Batch.commit());

  // Duplicate submission inside Round 2 still fails
  await assertFails(
    round2Ref.collection("submissions").doc(ALICE_UID).update({
      score: 100,
      fixedCount: 20,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("PII isolation: WhatsApp contact is strictly owner and admin only", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const ref = ctx.firestore().collection("events").doc(EVENT_ID);
    await ref.collection("contacts").doc(ALICE_UID).set(validContactPayload(ALICE_UID));
    await ref.collection("submissions").doc(ALICE_UID).set(validSubmissionPayload(ALICE_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();

  // Owner & Admin can read Alice's contact
  await assertSucceeds(aliceDb.collection("events").doc(EVENT_ID).collection("contacts").doc(ALICE_UID).get());
  await assertSucceeds(adminDb.collection("events").doc(EVENT_ID).collection("contacts").doc(ALICE_UID).get());
  await assertSucceeds(adminDb.collection("events").doc(EVENT_ID).collection("contacts").get());

  // Another contestant CANNOT read or list contacts (no phone leak!)
  await assertFails(bobDb.collection("events").doc(EVENT_ID).collection("contacts").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("events").doc(EVENT_ID).collection("contacts").get());
});

test("Leaderboard queries & admin disqualification moderation", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const ref = ctx.firestore().collection("events").doc(EVENT_ID);
    await ref.collection("contacts").doc(ALICE_UID).set(validContactPayload(ALICE_UID));
    await ref.collection("submissions").doc(ALICE_UID).set(validSubmissionPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const aliceSubRef = (db) => db.collection("events").doc(EVENT_ID).collection("submissions").doc(ALICE_UID);

  // Regular user can list ACTIVE leaderboard entries only
  await assertSucceeds(
    bobDb.collection("events").doc(EVENT_ID).collection("submissions")
      .where("eventId", "==", EVENT_ID)
      .where("status", "==", "ACTIVE")
      .get()
  );
  // Unfiltered list rejected for non-admin
  await assertFails(bobDb.collection("events").doc(EVENT_ID).collection("submissions").get());

  // Non-admin cannot disqualify Alice
  await assertFails(
    aliceSubRef(bobDb).update({
      status: "DISQUALIFIED",
      disqualifiedReason: "Fake report",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can disqualify Alice with reason
  await assertSucceeds(
    aliceSubRef(adminDb).update({
      status: "DISQUALIFIED",
      disqualifiedReason: "Akun ganda terdeteksi",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin cannot tamper with immutable score/duration
  await assertFails(
    aliceSubRef(adminDb).update({
      score: 10,
      fixedCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Once disqualified, other users cannot fetch Alice's submission directly
  await assertFails(aliceSubRef(bobDb).get());

  // Owner & admin can still view Alice's disqualified submission
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceSubRef(aliceDb).get());
  await assertSucceeds(adminDb.collection("events").doc(EVENT_ID).collection("submissions")
    .where("eventId", "==", EVENT_ID)
    .get());

  // Admin can restore Alice back to ACTIVE (removes disqualifiedReason via FieldValue.delete() equivalent)
  const adminRef = aliceSubRef(adminDb);
  await assertSucceeds(
    adminRef.update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});
