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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write user state or notes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      selectedRoleId: "teacher",
      darkMode: false,
      readerFontScale: 1.0,
      bookmarkedTopicIds: [],
      completedChecklistIds: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
});

test("Owner can create and partially update handbook preferences with valid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Mamosta Alice",
      selectedRoleId: "teacher",
      darkMode: false,
      readerFontScale: 1.0,
      bookmarkedTopicIds: ["p1_ch1_t1"],
      completedChecklistIds: ["chk1"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedRoleId: "principal",
      darkMode: true,
      bookmarkedTopicIds: ["p1_ch1_t1", "p1_ch4_t5"],
      updatedAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      darkMode: false,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid role enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedRoleId: "superadmin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks reading and writing another user's profile and notes", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      selectedRoleId: "counselor",
      darkMode: false,
      readerFontScale: 1.0,
      bookmarkedTopicIds: [],
      completedChecklistIds: [],
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).collection("notes").doc("note_1").set({
      userId: BOB_UID,
      title: "Private counselor note",
      body: "Confidential details",
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ darkMode: true, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("note_1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("note_1").delete());
});

test("Owner can CRUD personal notes without @DocumentId id field and list empty subcollection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Listing empty subcollection succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());

  // Valid create payload (no `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      topicId: "p1_ch4_t5",
      title: "ADHD Meeting",
      body: "Discuss 5-minute movement breaks.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject storing redundant @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      title: "Bad Note",
      body: "Contains forbidden id field.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "ADHD Classroom Plan",
      body: "Agreed on movement breaks and quiet corner.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner list and delete succeed
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());
});

test("Owner can CRUD detailed staff profiles while other users and unauthenticated users are blocked", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Unauthenticated blocked
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("staff_profiles").get());

  // Empty list succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("staff_profiles").get());

  // Valid create (no redundant @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("staff_profiles").doc("staff_01").set({
      userId: ALICE_UID,
      fullName: "یووسف بورهان",
      roleTitle: "بەڕێوەبەری قوتابخانە",
      department: "بەڕێوەبردن و سەرپەرشتی",
      qualification: "بەکالۆریۆس لە پەروەردە",
      experienceYears: "١٠ ساڵ",
      gradesTaught: "هەموو پۆلەکان",
      phoneNumber: "07500000000",
      email: "staff@nami.edu",
      bio: "سەرپەرشتی گشتی قوتابخانە",
      responsibilities: "بەڕێوەبردن و کوالیتی",
      achievements: "پەرەپێدانی سیستەم",
      goals: "بەرزکردنەوەی ئاستی فێربوون",
      officeHours: "٨:٠٠ - ٢:٠٠",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves immutable createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("staff_profiles").doc("staff_01").update({
      bio: "نوێکردنەوەی پرۆفایلی بەڕێوەبەر",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("staff_profiles").doc("staff_01").update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("staff_profiles").doc("staff_01").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("staff_profiles").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("staff_profiles").doc("staff_01").update({
      bio: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
