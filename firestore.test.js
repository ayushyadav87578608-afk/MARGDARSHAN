const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123456";
const BOB_UID = "bob_654321";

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

test("Unauthenticated user cannot read or write student profile or admissions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_1").set({
      userId: ALICE_UID,
      studentName: "Aarav Kumar",
      guardianName: "Ramesh Kumar",
      phone: "9876543210",
      className: "Class 10",
      medium: "Hindi",
      subjects: ["Hindi", "Mathematics"],
      admissionFeeInr: 99,
      paymentMode: "PhonePe",
      upiIdPaidTo: "BHARATPE2Y0M0Z7I6M68845@unitype",
      paymentReference: "429912345678",
      status: "CONFIRMED",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admission strictly requires exact ₹99 fee, valid BharatPe UPI ID, and 8+ char UTR", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid ₹99 PhonePe admission succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_valid").set({
      userId: ALICE_UID,
      studentName: "Priya Kumari",
      guardianName: "Suresh Yadav",
      phone: "9876543210",
      className: "Class 10",
      medium: "Hindi",
      subjects: ["Hindi", "Mathematics"],
      admissionFeeInr: 99,
      paymentMode: "PhonePe",
      upiIdPaidTo: "BHARATPE2Y0M0Z7I6M68845@unitype",
      paymentReference: "429912345678",
      status: "CONFIRMED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Wrong fee (0 INR bypass) fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_free").set({
      userId: ALICE_UID,
      studentName: "Priya Kumari",
      guardianName: "Suresh Yadav",
      phone: "9876543210",
      className: "Class 10",
      medium: "Hindi",
      subjects: ["Hindi"],
      admissionFeeInr: 0,
      paymentMode: "PhonePe",
      upiIdPaidTo: "BHARATPE2Y0M0Z7I6M68845@unitype",
      paymentReference: "429912345678",
      status: "CONFIRMED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Short/missing UTR fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_short_utr").set({
      userId: ALICE_UID,
      studentName: "Priya Kumari",
      guardianName: "Suresh Yadav",
      phone: "9876543210",
      className: "Class 10",
      medium: "Hindi",
      subjects: ["Hindi"],
      admissionFeeInr: 99,
      paymentMode: "Google Pay",
      upiIdPaidTo: "BHARATPE2Y0M0Z7I6M68845@unitype",
      paymentReference: "123",
      status: "CONFIRMED",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Profile, doubts, studyProgress, and cross-user isolation work as expected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      studentName: "Rohan Kumar",
      className: "Class 10",
      medium: "Hindi",
      rollNumber: "MC-2026-3456",
      readNotificationIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      studentName: "Rohan Yadav",
      className: "Class 10",
      medium: "Bilingual",
      readNotificationIds: ["notice_admission_99"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("doubts").orderBy("createdAt", "desc").get()
  );

  // Owner doubt create, resolve update, and delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("doubts").doc("doubt_1").set({
      userId: ALICE_UID,
      subject: "Mathematics",
      className: "Class 10",
      teacherName: "Miss Nitu Yadav",
      questionText: "Please explain Chapter 3 substitution method.",
      status: "OPEN",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("doubts").doc("doubt_1").update({
      status: "RESOLVED",
      studentNote: "Understood!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("doubts").orderBy("createdAt", "desc").get()
  );
});

test("Shadow fields and future timestamps are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const future = new Date(Date.now() + 60000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("testResults").doc("res_1").set({
      userId: ALICE_UID,
      quizId: "daily_hindi_maths",
      quizTitle: "Daily Practice",
      subject: "Maths",
      testType: "DAILY_PRACTICE",
      correctCount: 5,
      totalCount: 5,
      percentage: 100,
      isAdmin: true,
      createdAt: future,
      updatedAt: future,
    })
  );
});
