const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice123";
const BOB_UID = "bob456";
const CHARLIE_UID = "charlie789";
const PAIR_ALICE_BOB = `${ALICE_UID}_${BOB_UID}`;
const PAIR_ALICE_CHARLIE = `${ALICE_UID}_${CHARLIE_UID}`;

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write profiles, friendships, chats, or leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").get());
  await assertFails(unauthDb.collection("friendships").doc(PAIR_ALICE_BOB).get());
  await assertFails(unauthDb.collection("chats").doc(PAIR_ALICE_BOB).get());
});

test("Owner can update photoBase64 and online presence on profile and leaderboard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Zana",
      nativeLanguage: "badini",
      currentLevel: "A1",
      placementCompleted: false,
      xp: 10,
      streakDays: 1,
      themeMode: "system",
      photoBase64: "abc123base64",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Zana",
      nativeLanguage: "badini",
      currentLevel: "A1",
      xp: 10,
      streakDays: 1,
      photoBase64: "abc123base64",
      online: true,
      lastSeenAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      online: false,
      lastSeenAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Friend requests: requester sends pending, only recipient can accept, non-accepted cannot chat", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Alice sends pending request to Bob
  await assertSucceeds(
    aliceDb.collection("friendships").doc(PAIR_ALICE_BOB).set({
      pairId: PAIR_ALICE_BOB,
      memberUids: [ALICE_UID, BOB_UID],
      requesterId: ALICE_UID,
      recipientId: BOB_UID,
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice CANNOT self-accept her own request
  await assertFails(
    aliceDb.collection("friendships").doc(PAIR_ALICE_BOB).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Unaccepted request CANNOT send chat messages
  await assertFails(
    aliceDb
      .collection("chats")
      .doc(PAIR_ALICE_BOB)
      .collection("messages")
      .doc("msg_1")
      .set({
        pairId: PAIR_ALICE_BOB,
        memberUids: [ALICE_UID, BOB_UID],
        senderId: ALICE_UID,
        recipientId: BOB_UID,
        text: "Hello before accept",
        status: "SENT",
        createdAt: ts,
      })
  );

  // Charlie cannot read Alice-Bob friendship
  await assertFails(charlieDb.collection("friendships").doc(PAIR_ALICE_BOB).get());

  // Bob accepts the request
  await assertSucceeds(
    bobDb.collection("friendships").doc(PAIR_ALICE_BOB).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Scoped list queries succeed
  await assertSucceeds(
    aliceDb.collection("friendships").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("friendships").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Reject test on separate request Alice -> Charlie
  await assertSucceeds(
    aliceDb.collection("friendships").doc(PAIR_ALICE_CHARLIE).set({
      pairId: PAIR_ALICE_CHARLIE,
      memberUids: [ALICE_UID, CHARLIE_UID],
      requesterId: ALICE_UID,
      recipientId: CHARLIE_UID,
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    charlieDb.collection("friendships").doc(PAIR_ALICE_CHARLIE).delete()
  );
});

test("Accepted friends can chat and recipient advances WhatsApp SENT -> DELIVERED -> SEEN", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const admin = context.firestore();
    const ts = new Date(Date.now() - 10000);
    await admin.collection("friendships").doc(PAIR_ALICE_BOB).set({
      pairId: PAIR_ALICE_BOB,
      memberUids: [ALICE_UID, BOB_UID],
      requesterId: ALICE_UID,
      recipientId: BOB_UID,
      status: "accepted",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  // Alice creates chat summary & sends message
  await assertSucceeds(
    aliceDb.collection("chats").doc(PAIR_ALICE_BOB).set({
      pairId: PAIR_ALICE_BOB,
      memberUids: [ALICE_UID, BOB_UID],
      lastMessageText: "Good morning friend!",
      lastSenderId: ALICE_UID,
      lastMessageStatus: "SENT",
      unreadForUid: BOB_UID,
      unreadCount: 1,
      lastMessageAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("chats")
      .doc(PAIR_ALICE_BOB)
      .collection("messages")
      .doc("msg_1")
      .set({
        pairId: PAIR_ALICE_BOB,
        memberUids: [ALICE_UID, BOB_UID],
        senderId: ALICE_UID,
        recipientId: BOB_UID,
        text: "Good morning friend!",
        status: "SENT",
        createdAt: ts,
      })
  );

  // Sender Alice CANNOT spoof SEEN on her own sent message
  await assertFails(
    aliceDb
      .collection("chats")
      .doc(PAIR_ALICE_BOB)
      .collection("messages")
      .doc("msg_1")
      .update({
        status: "SEEN",
        seenAt: new Date(Date.now() - 1000),
      })
  );

  // Recipient Bob marks DELIVERED then SEEN
  await assertSucceeds(
    bobDb
      .collection("chats")
      .doc(PAIR_ALICE_BOB)
      .collection("messages")
      .doc("msg_1")
      .update({
        status: "DELIVERED",
        deliveredAt: new Date(Date.now() - 2000),
      })
  );

  await assertSucceeds(
    bobDb
      .collection("chats")
      .doc(PAIR_ALICE_BOB)
      .collection("messages")
      .doc("msg_1")
      .update({
        status: "SEEN",
        seenAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    bobDb.collection("chats").doc(PAIR_ALICE_BOB).update({
      lastMessageText: "Good morning friend!",
      lastSenderId: ALICE_UID,
      lastMessageStatus: "SEEN",
      unreadForUid: BOB_UID,
      unreadCount: 0,
      lastMessageAt: ts,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Scoped message list query passes; third-party Charlie fails
  await assertSucceeds(
    bobDb
      .collection("chats")
      .doc(PAIR_ALICE_BOB)
      .collection("messages")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );
  await assertFails(
    charlieDb
      .collection("chats")
      .doc(PAIR_ALICE_BOB)
      .collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
});

test("Admin rayanitawfiq@gmail.com can inspect users, upgrade/downgrade plan, ban/unban, and approve support requests; regular users cannot escalate", async () => {
  const ADMIN_UID = "admin_rayan";
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: "rayanitawfiq@gmail.com", email_verified: true })
    .firestore();
  const ts = new Date(Date.now() - 10000);

  // Regular user CANNOT create profile with pre-set pro plan or banned=true
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Zana",
      nativeLanguage: "badini",
      currentLevel: "A1",
      placementCompleted: false,
      xp: 0,
      streakDays: 0,
      themeMode: "system",
      plan: "pro",
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular user creates normal basic profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Zana",
      nativeLanguage: "badini",
      currentLevel: "A1",
      placementCompleted: false,
      xp: 0,
      streakDays: 0,
      themeMode: "system",
      plan: "basic",
      banned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular user CANNOT self-upgrade to pro or read other users
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      plan: "pro",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Alice submits Pro upgrade support request
  await assertSucceeds(
    aliceDb.collection("supportRequests").doc("req_alice").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      displayName: "Zana",
      requestedPlan: "pro",
      note: "Please upgrade my account to Pro",
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice CANNOT approve her own support request
  await assertFails(
    aliceDb.collection("supportRequests").doc("req_alice").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can list all users, read support requests, approve & upgrade Alice to pro
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("supportRequests").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      plan: "pro",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("supportRequests").doc("req_alice").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can downgrade back to basic and ban Alice; once banned, Alice is blocked from friend requests
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      plan: "basic",
      banned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("friendships").doc(PAIR_ALICE_BOB).set({
      pairId: PAIR_ALICE_BOB,
      memberUids: [ALICE_UID, BOB_UID],
      requesterId: ALICE_UID,
      recipientId: BOB_UID,
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin unbans Alice -> Alice can update her own preferences again
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      banned: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 25,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

