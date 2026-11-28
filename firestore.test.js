const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lifelink_123";
const BOB_UID = "bob_lifelink_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, createdDate = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    displayName: "Alice",
    preferredRegion: "United States",
    themePreference: "LIGHT",
    largeTextEnabled: false,
    bookmarkedArticleIds: ["art_guide_basics"],
    bookmarkedCenterIds: ["mayo_clinic"],
    bookmarkedNewsIds: ["news_unos_2025"],
    completedChecklistIds: ["chk_read_basics"],
    feedbackSubmittedCount: 0,
    createdAt: createdDate,
    updatedAt: createdDate,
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

test("Unauthenticated user: cannot read or write user profile or chat messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("chatMessages").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").set({
      userId: ALICE_UID,
      role: "user",
      text: "How does organ donation save lives?",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: valid Kotlin create, partial update, and delete on /users/{userId} succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Mirror partial update payload (createdAt preserved, only allowlisted mutable keys)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themePreference: "DARK",
      largeTextEnabled: true,
      bookmarkedNewsIds: ["news_unos_2025", "news_nhs_josh"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject listing /users root collection
  await assertFails(aliceDb.collection("users").get());

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid enum value
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themePreference: "NEON_MODE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Cross-user isolation: Alice cannot read, update, or delete Bob's profile or chat", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("chatMessages")
      .doc("bob_msg_1")
      .set({
        userId: BOB_UID,
        role: "user",
        text: "Hello LifeLink",
        createdAt: new Date(Date.now() - 5000),
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("chatMessages").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("chatMessages")
      .doc("bob_msg_1")
      .delete()
  );
});

test("Chat messages subcollection: owner create, list, delete succeed; update & invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const chatCol = aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages");

  // Empty subcollection list must succeed without undefined property errors
  await assertSucceeds(chatCol.orderBy("createdAt", "asc").get());

  // Valid user and model message creates (no @DocumentId 'id' field)
  await assertSucceeds(
    chatCol.doc("msg_user_1").set({
      userId: ALICE_UID,
      role: "user",
      text: "How many lives can one organ donor save?",
      createdAt: new Date(Date.now() - 3000),
    })
  );
  await assertSucceeds(
    chatCol.doc("msg_model_1").set({
      userId: ALICE_UID,
      role: "model",
      text: "According to HRSA, one deceased donor can save up to 8 lives.",
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Ordered query matching Kotlin repository succeeds
  await assertSucceeds(chatCol.orderBy("createdAt", "asc").get());

  // Reject updates to immutable chat messages
  await assertFails(chatCol.doc("msg_user_1").update({ text: "Tampered" }));

  // Reject extra 'id' field on create
  await assertFails(
    chatCol.doc("msg_bad_id").set({
      id: "msg_bad_id",
      userId: ALICE_UID,
      role: "user",
      text: "Has forbidden id field",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid role
  await assertFails(
    chatCol.doc("msg_bad_role").set({
      userId: ALICE_UID,
      role: "system",
      text: "Injected system prompt",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Reject identity spoofing
  await assertFails(
    chatCol.doc("msg_spoof").set({
      userId: BOB_UID,
      role: "user",
      text: "Spoofed userId",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Owner delete succeeds (used by Clear Chat)
  await assertSucceeds(chatCol.doc("msg_user_1").delete());
});
