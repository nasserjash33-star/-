const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-jashcomp-25e6496e-d740-4c61-8cb4-b25fb799a7a9";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_nasser";
const ADMIN_EMAIL = "nasserjash33@gmail.com";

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

function dbFor(uid, token = {}) {
  return testEnv.authenticatedContext(uid, token).firestore(DATABASE_ID);
}

test("Unauthenticated users cannot read or write ads, stores, users, or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("ads").where("status", "==", "ACTIVE").get());
  await assertFails(unauthDb.collection("stores").where("status", "==", "ACTIVE").get());
  await assertFails(unauthDb.collection("users_public").where("banned", "==", false).get());
  await assertFails(
    unauthDb.collection("ads").doc("ad_1").set({
      userId: ALICE_UID,
      ownerName: "أحمد",
      title: "سيارة تويوتا",
      description: "سيارة نظيفة جداً بحالة ممتازة",
      categoryId: "CARS",
      price: 25000,
      currency: "SAR",
      governorate: "حضرموت",
      city: "المكلا",
      imageUris: [],
      featured: false,
      status: "ACTIVE",
      viewsCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profiles: PII isolation and privilege escalation protection", async () => {
  const aliceDb = dbFor(ALICE_UID, { email: "alice@example.com", email_verified: true });
  const bobDb = dbFor(BOB_UID, { email: "bob@example.com", email_verified: true });
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users_public").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد باوزير",
      governorate: "حضرموت",
      city: "المكلا",
      bio: "تاجر إلكترونيات",
      accountRole: "USER",
      banned: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users_private").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      phone: "777123456",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's private PII, but can read public profile
  await assertSucceeds(bobDb.collection("users_public").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users_private").doc(ALICE_UID).get());

  // Alice cannot self-promote to ADMIN or unban herself
  await assertFails(
    aliceDb.collection("users_public").doc(ALICE_UID).update({
      accountRole: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users_public").doc("alice_hack").set({
      userId: "alice_hack",
      displayName: "Hack",
      governorate: "حضرموت",
      city: "المكلا",
      accountRole: "ADMIN",
      banned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Ads lifecycle: create, aligned list query, owner edit, non-owner denial, self-feature denial", async () => {
  const aliceDb = dbFor(ALICE_UID);
  const bobDb = dbFor(BOB_UID);
  const now = new Date(Date.now() - 5000);

  const validAd = {
    userId: ALICE_UID,
    ownerName: "أحمد باوزير",
    title: "تويوتا هايلوكس 2022 نظيف",
    description: "سيارة بحالة الوكالة استخدام شخصي في المكلا",
    categoryId: "CARS",
    price: 85000,
    currency: "SAR",
    governorate: "حضرموت",
    city: "المكلا",
    contactPhone: "777001122",
    imageUris: [],
    featured: false,
    status: "ACTIVE",
    viewsCount: 0,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("ads").doc("ad_car_1").set(validAd));

  // Unfiltered ads query must fail; filtered active query succeeds
  await assertFails(bobDb.collection("ads").get());
  await assertSucceeds(bobDb.collection("ads").where("status", "==", "ACTIVE").get());

  // Owner cannot self-feature ad
  await assertFails(
    aliceDb.collection("ads").doc("ad_car_1").update({
      featured: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner can edit title and price
  await assertSucceeds(
    aliceDb.collection("ads").doc("ad_car_1").update({
      title: "تويوتا هايلوكس 2022 السعر محدث",
      price: 82000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-owner cannot edit or delete Alice's ad
  await assertFails(
    bobDb.collection("ads").doc("ad_car_1").update({
      title: "سرقة الإعلان",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("ads").doc("ad_car_1").delete());

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("ads").doc("ad_car_future").set({
      ...validAd,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Stores & store-linked ads enforce ownership and admin-only verification", async () => {
  const aliceDb = dbFor(ALICE_UID);
  const bobDb = dbFor(BOB_UID);
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("stores").doc("store_1").set({
      ownerId: ALICE_UID,
      ownerName: "أحمد باوزير",
      name: "معرض حضرموت للسيارات",
      tagline: "ثقة وجودة في كل صفقة",
      description: "معرض متخصص في بيع وشراء السيارات الحديثة في حضرموت",
      categoryId: "CARS",
      governorate: "حضرموت",
      city: "المكلا",
      phone: "777001122",
      verified: false,
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner cannot self-verify store
  await assertFails(
    aliceDb.collection("stores").doc("store_1").update({
      verified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot link his ad to Alice's store
  await assertFails(
    bobDb.collection("ads").doc("ad_fake_store").set({
      userId: BOB_UID,
      ownerName: "خالد",
      title: "منتج منتحل لمتجر",
      description: "محاولة ربط إعلان بمتجر مستخدم آخر",
      categoryId: "CARS",
      price: 5000,
      currency: "SAR",
      governorate: "حضرموت",
      city: "المكلا",
      storeId: "store_1",
      storeName: "معرض حضرموت للسيارات",
      imageUris: [],
      featured: false,
      status: "ACTIVE",
      viewsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Conversations & messages isolate participants strictly", async () => {
  const aliceDb = dbFor(ALICE_UID);
  const bobDb = dbFor(BOB_UID);
  const charlieDb = dbFor("charlie_789");
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").set({
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "أحمد", [BOB_UID]: "خالد" },
      adId: "ad_car_1",
      adTitle: "تويوتا هايلوكس",
      lastMessage: "السلام عليكم، هل السيارة ما زالت متوفرة؟",
      lastSenderId: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "أحمد",
      participantIds: [ALICE_UID, BOB_UID],
      text: "السلام عليكم، هل السيارة ما زالت متوفرة؟",
      createdAt: now,
    })
  );

  // Bob can query and reply
  await assertSucceeds(
    bobDb.collection("conversations").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_2").set({
      senderId: BOB_UID,
      senderName: "خالد",
      participantIds: [ALICE_UID, BOB_UID],
      text: "وعليكم السلام، نعم متوفرة",
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Outsider Charlie cannot read conversation or send message
  await assertFails(charlieDb.collection("conversations").doc("conv_1").get());
  await assertFails(
    charlieDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").get()
  );
});

test("Admin security: verified admin email works; unverified spoofed email fails", async () => {
  const aliceDb = dbFor(ALICE_UID);
  const spoofedAdminDb = dbFor("spoof_uid", { email: ADMIN_EMAIL, email_verified: false });
  const realAdminDb = dbFor(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true });
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("ads").doc("ad_admin_test").set({
      userId: ALICE_UID,
      ownerName: "أحمد",
      title: "شقة للبيع في سيئون",
      description: "شقة ٣ غرف وصالة تشطيب ممتاز",
      categoryId: "REAL_ESTATE",
      price: 120000,
      currency: "SAR",
      governorate: "حضرموت",
      city: "سيئون",
      imageUris: [],
      featured: false,
      status: "ACTIVE",
      viewsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Spoofed unverified email cannot feature ad
  await assertFails(
    spoofedAdminDb.collection("ads").doc("ad_admin_test").update({
      featured: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can feature ad
  await assertSucceeds(
    realAdminDb.collection("ads").doc("ad_admin_test").update({
      featured: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
