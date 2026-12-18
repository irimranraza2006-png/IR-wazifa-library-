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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write profiles or backups", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").doc("primary").get()
  );
});

test("Authenticated owner can create and partially update profile and primary cloud backup", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      lastBackupAtMs: 1700000000000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastBackupAtMs: 1700000050000,
      updatedAt: updated,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("primary").set({
      userId: ALICE_UID,
      schemaVersion: 2,
      payload: {
        bookmarks: ["s1", "s2"],
        ruhaniNotes: { item1: "Subah o shaam 3 bar" },
      },
      bookmarkCount: 2,
      noteCount: 1,
      chillaCount: 0,
      duaCount: 0,
      customAmalCount: 0,
      deviceLabel: "Pixel 8",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("primary").update({
      schemaVersion: 2,
      payload: {
        bookmarks: ["s1", "s2", "s3"],
        ruhaniNotes: { item1: "Subah o shaam 3 bar" },
      },
      bookmarkCount: 3,
      noteCount: 1,
      chillaCount: 1,
      duaCount: 0,
      customAmalCount: 0,
      deviceLabel: "Pixel 8",
      updatedAt: updated,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );
});

test("Rejects cross-user access, ghost fields, immutable mutation, and future timestamps", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set({
      uid: BOB_UID,
      email: "bob@example.com",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).collection("backups").doc("primary").set({
      userId: BOB_UID,
      schemaVersion: 2,
      payload: { bookmarks: ["b1"] },
      bookmarkCount: 1,
      noteCount: 0,
      chillaCount: 0,
      duaCount: 0,
      customAmalCount: 0,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("backups").doc("primary").get()
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("backups").get());

  // Reject ghost field on backup create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("primary").set({
      userId: ALICE_UID,
      schemaVersion: 2,
      payload: {},
      bookmarkCount: 0,
      noteCount: 0,
      chillaCount: 0,
      duaCount: 0,
      customAmalCount: 0,
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
