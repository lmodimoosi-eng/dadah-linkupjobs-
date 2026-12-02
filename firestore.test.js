const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const CHARLIE_UID = "charlie_uid_789";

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

test("Unauthenticated users can browse PUBLIC listings, cannot write or read private collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("listings").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("listings").get());
  await assertFails(
    unauthDb.collection("listings").doc("unauth_post").set({
      userId: ALICE_UID,
      category: "JOB",
      statusBadge: "SEEKING_JOB",
      title: "Unauthorized",
      description: "Should fail",
      town: "Gaborone",
      country: "Botswana",
      authorName: "Anon",
      visualTheme: "GENERAL",
      visibility: "PUBLIC",
      boostCount: 0,
      verified: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("chats").where("participantUids", "array-contains", ALICE_UID).get());
});

test("User profile: owner can create and update own profile, cannot self-verify or read others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Lyndon Modimoosi",
      town: "Serowe",
      headline: "Electrician",
      bio: "Electrical NCC & Maintenance Fitting",
      contactNumber: "74105073",
      skills: ["Electrical NCC", "PRDP P4"],
      verified: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot escalate verified status or mutate userId/createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      verified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      town: "Gaborone",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or overwrite Alice's private profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      town: "Francistown",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Listings: valid Kotlin-mirrored create, public query, community boost, and owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const validListing = {
    userId: ALICE_UID,
    category: "JOB",
    statusBadge: "SEEKING_JOB",
    title: "Electrician",
    subtitlePill: "1-3 Years",
    description: "I am holding Electrical NCC, Maintenance Fitting NCC, Class C, PRDP P4.",
    town: "Serowe",
    country: "Botswana",
    authorName: "Lyndon Modimoosi",
    contactLine: "74105073",
    visualTheme: "ELECTRICAL",
    visibility: "PUBLIC",
    boostCount: 0,
    verified: false,
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(aliceDb.collection("listings").doc("listing_1").set(validListing));

  // Reject ghost `id` field or self-verification
  await assertFails(
    aliceDb.collection("listings").doc("listing_bad").set({
      ...validListing,
      id: "listing_bad",
    })
  );
  await assertFails(
    aliceDb.collection("listings").doc("listing_verified").set({
      ...validListing,
      verified: true,
    })
  );

  // Filtered PUBLIC query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("listings").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("listings").get());

  // Bob can boost (+1) a public listing, but cannot edit its title or delete it
  await assertSucceeds(
    bobDb.collection("listings").doc("listing_1").update({
      boostCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("listings").doc("listing_1").update({
      title: "Hijacked Job",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("listings").doc("listing_1").delete());

  // Draft listing is private to owner
  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_draft").set({
      ...validListing,
      visibility: "DRAFT",
    })
  );
  await assertFails(bobDb.collection("listings").doc("listing_draft").get());
  await assertSucceeds(aliceDb.collection("listings").where("userId", "==", ALICE_UID).get());
});

test("Chats & messages: only participants can read, create, and post messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const participants = [ALICE_UID, BOB_UID];

  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_1").set({
      participantUids: participants,
      starterUid: ALICE_UID,
      starterName: "Lyndon Modimoosi",
      recipientUid: BOB_UID,
      recipientName: "Kabo T.",
      listingId: "listing_1",
      listingTitle: "Electrician",
      lastMessage: "Dumela! Is this role still open?",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(charlieDb.collection("chats").doc("chat_1").get());

  await assertSucceeds(
    bobDb.collection("chats").doc("chat_1").collection("messages").doc("msg_1").set({
      senderId: BOB_UID,
      senderName: "Kabo T.",
      text: "Ee rra, please send your certificates.",
      participantUids: participants,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("chats")
      .doc("chat_1")
      .collection("messages")
      .where("participantUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    charlieDb.collection("chats").doc("chat_1").collection("messages").doc("msg_1").get()
  );
  await assertFails(
    charlieDb.collection("chats").doc("chat_1").collection("messages").get()
  );
  const charlieSnap = await assertSucceeds(
    charlieDb
      .collection("chats")
      .doc("chat_1")
      .collection("messages")
      .where("participantUids", "array-contains", CHARLIE_UID)
      .get()
  );
  if (!charlieSnap.empty) {
    throw new Error("Expected empty query result for non-participant Charlie");
  }
});
