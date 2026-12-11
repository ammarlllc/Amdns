const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  query,
  where,
  serverTimestamp,
} = require("/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/firestore");

const PROJECT_ID = "demo-no-project";
const DB_ID = "ai-studio-android-lunapart-f322ac3b-abb4-4333-addd-4ff62a8f0c97";

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: "127.0.0.1",
      port: 8085,
      rules: fs.readFileSync("firestore.rules", "utf8"),
    },
  });
});

test.after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

function getDb(context) {
  return context.firestore();
}

function validUserPayload(uid, gender = "FEMALE") {
  return {
    userId: uid,
    displayName: "Ayesha",
    avatarUrl: "",
    gender,
    age: 20,
    bio: "Voice party lover",
    distanceKm: 1.8,
    vipLevel: 0,
    activeBadge: "",
    badges: [],
    animatedAvatarFrame: "",
    unlockedRoomBackgrounds: [],
    customVoicePackUrl: "",
    relationshipStatus: "",
    relationshipPartnerName: "",
    online: true,
    banned: false,
    voiceVerified: true,
    coins: 300,
    diamonds: 0,
    followingCount: 0,
    friendsCount: 0,
    followersCount: 0,
    visitorsCount: 0,
    agencyId: "",
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

test("unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = getDb(testEnv.unauthenticatedContext());
  await assertFails(getDoc(doc(unauthDb, "users", "user_a")));
  await assertFails(getDocs(query(collection(unauthDb, "users"), where("banned", "==", false))));
  await assertFails(setDoc(doc(unauthDb, "users", "user_a"), validUserPayload("user_a")));
});

test("user profile creation prevents privilege escalation and allows valid profile", async () => {
  const userACtx = testEnv.authenticatedContext("user_a", {
    email: "ayesha@example.com",
    email_verified: true,
  });
  const dbA = getDb(userACtx);

  // Reject self-assigned VIP 5+
  await assertFails(
    setDoc(doc(dbA, "users", "user_a"), {
      ...validUserPayload("user_a"),
      vipLevel: 6,
    })
  );

  // Reject self-assigned excessive coins
  await assertFails(
    setDoc(doc(dbA, "users", "user_a"), {
      ...validUserPayload("user_a"),
      coins: 50000,
    })
  );

  // Reject self-assigned badges
  await assertFails(
    setDoc(doc(dbA, "users", "user_a"), {
      ...validUserPayload("user_a"),
      badges: ["OFFICIAL"],
      activeBadge: "OFFICIAL",
    })
  );

  // Reject ADMIN gender for non-admin
  await assertFails(
    setDoc(doc(dbA, "users", "user_a"), validUserPayload("user_a", "ADMIN"))
  );

  // Allow valid user profile creation
  await assertSucceeds(setDoc(doc(dbA, "users", "user_a"), validUserPayload("user_a")));
  await assertSucceeds(
    setDoc(doc(dbA, "users", "user_a", "private", "info"), {
      userId: "user_a",
      email: "ayesha@example.com",
      updatedAt: serverTimestamp(),
    })
  );
});

test("private subcollection isolation and list query alignment", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = getDb(ctx);
    await setDoc(doc(adminDb, "users", "user_a"), validUserPayload("user_a"));
    await setDoc(doc(adminDb, "users", "user_a", "private", "info"), {
      userId: "user_a",
      email: "ayesha@example.com",
      updatedAt: serverTimestamp(),
    });
    await setDoc(doc(adminDb, "users", "user_b"), {
      ...validUserPayload("user_b", "MALE"),
      displayName: "Zain",
      banned: true,
    });
  });

  const dbB = getDb(
    testEnv.authenticatedContext("user_b", { email: "zain@example.com", email_verified: true })
  );

  // Cross-user private doc read denied
  await assertFails(getDoc(doc(dbB, "users", "user_a", "private", "info")));

  // Unfiltered users list fails because banned users are excluded for non-admin
  await assertFails(getDocs(collection(dbB, "users")));

  // Filtered discovery query matching LunaRepository succeeds
  await assertSucceeds(
    getDocs(query(collection(dbB, "users"), where("banned", "==", false)))
  );
});

test("strict anti-link / anti-spam filter blocks URLs and @handles in private & room chats", async () => {
  const uidA = "user_a";
  const uidB = "user_b";
  const convoId = `${uidA}_${uidB}`;

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = getDb(ctx);
    await setDoc(doc(db, "rooms", "room_1"), {
      hostId: uidA,
      hostName: "Ayesha",
      title: "Music Lounge",
      category: "Chat",
      roomLevel: 1,
      listenerCount: 1,
      backgroundTheme: "DEFAULT",
      active: true,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
    await setDoc(doc(db, "conversations", convoId), {
      participantUids: [uidA, uidB],
      lastMessage: "",
      lastSenderId: uidA,
      messageCount: 0,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  });

  const dbA = getDb(testEnv.authenticatedContext(uidA));

  // Block URL in room chat
  await assertFails(
    setDoc(doc(dbA, "rooms", "room_1", "messages", "msg_url"), {
      roomId: "room_1",
      senderId: uidA,
      senderName: "Ayesha",
      type: "CHAT",
      text: "Check https://spam.com now",
      createdAt: serverTimestamp(),
    })
  );

  // Block @handle in private chat
  await assertFails(
    setDoc(doc(dbA, "conversations", convoId, "messages", "pm_handle"), {
      conversationId: convoId,
      participantUids: [uidA, uidB],
      senderId: uidA,
      senderName: "Ayesha",
      type: "TEXT",
      text: "DM me @mytelegram",
      coinsSpent: 30,
      createdAt: serverTimestamp(),
    })
  );

  // Allow clean message
  await assertSucceeds(
    setDoc(doc(dbA, "conversations", convoId, "messages", "pm_clean"), {
      conversationId: convoId,
      participantUids: [uidA, uidB],
      senderId: uidA,
      senderName: "Ayesha",
      type: "TEXT",
      text: "Hello! Welcome to LunaParty!",
      coinsSpent: 30,
      createdAt: serverTimestamp(),
    })
  );
});

test("isAdmin requires verified owner email or admins doc, blocking unverified spoofing", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = getDb(ctx);
    await setDoc(doc(db, "moments", "m1"), {
      authorId: "user_a",
      authorName: "Ayesha",
      caption: "Party vibe",
      mediaType: "TEXT",
      likesCount: 0,
      commentsCount: 0,
      active: true,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  });

  // Unverified spoofed admin email MUST fail
  const spoofDb = getDb(
    testEnv.authenticatedContext("attacker_uid", {
      email: "nk3577850@gmail.com",
      email_verified: false,
    })
  );
  await assertFails(deleteDoc(doc(spoofDb, "moments", "m1")));
  await assertFails(
    setDoc(doc(spoofDb, "coin_packages", "pkg_hack"), {
      coins: 9999,
      pricePkr: 1,
      sortOrder: 1,
      active: true,
      updatedAt: serverTimestamp(),
    })
  );

  // Verified admin email succeeds for moderation, catalog, and wallet perks
  const adminDb = getDb(
    testEnv.authenticatedContext("real_admin_uid", {
      email: "nk3577850@gmail.com",
      email_verified: true,
    })
  );
  await assertSucceeds(
    setDoc(doc(adminDb, "coin_packages", "pkg_600"), {
      coins: 600,
      pricePkr: 350,
      badgeTag: "",
      sortOrder: 1,
      active: true,
      updatedAt: serverTimestamp(),
    })
  );
  await assertSucceeds(
    setDoc(doc(adminDb, "resellers", "reseller_ammar"), {
      resellerUserId: "ammar_reseller_01",
      displayName: "AMMAR H4CK3R",
      badgeLabel: "Reseller",
      online: true,
      discountNote: "15% Off",
      contactHandle: "ID: ammar_reseller_01",
      active: true,
      updatedAt: serverTimestamp(),
    })
  );
  await assertSucceeds(
    setDoc(doc(adminDb, "voice_packs", "vp_ammar"), {
      targetType: "USER",
      targetKey: "ammar_creator_override",
      title: "App Creator AMMAR H4CK3R",
      assetFileName: "app_creator_ammar.mp3",
      cloudAudioUrl: "",
      active: true,
      updatedAt: serverTimestamp(),
    })
  );
  await assertSucceeds(deleteDoc(doc(adminDb, "moments", "m1")));

  // User without email claim must also fail isAdmin checks cleanly
  const noEmailDb = getDb(testEnv.authenticatedContext("no_email_uid"));
  await assertFails(
    setDoc(doc(noEmailDb, "voice_packs", "vp_hack"), {
      targetType: "BADGE",
      targetKey: "OFFICIAL",
      title: "Hack",
      assetFileName: "official.mp3",
      active: true,
      updatedAt: serverTimestamp(),
    })
  );
});

test("withdrawals and agencies enforce owner checks and admin approval", async () => {
  const userADb = getDb(testEnv.authenticatedContext("user_a"));
  const userBDb = getDb(testEnv.authenticatedContext("user_b"));
  const adminDb = getDb(
    testEnv.authenticatedContext("admin_uid", {
      email: "nk3577850@gmail.com",
      email_verified: true,
    })
  );

  // User A creates withdrawal with PENDING status
  await assertSucceeds(
    setDoc(doc(userADb, "withdrawals", "w1"), {
      userId: "user_a",
      userName: "Ayesha",
      agencyId: "",
      diamonds: 500,
      payoutPkr: 1000,
      payoutMethod: "EASYPAISA",
      accountInfo: "03001234567",
      status: "PENDING",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    })
  );

  // User A cannot self-approve withdrawal
  await assertFails(
    updateDoc(doc(userADb, "withdrawals", "w1"), {
      status: "APPROVED",
      updatedAt: serverTimestamp(),
    })
  );

  // User B cannot read User A's withdrawal
  await assertFails(getDoc(doc(userBDb, "withdrawals", "w1")));

  // Admin can approve withdrawal
  await assertSucceeds(
    updateDoc(doc(adminDb, "withdrawals", "w1"), {
      status: "APPROVED",
      updatedAt: serverTimestamp(),
    })
  );
});
