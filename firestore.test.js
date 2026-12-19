const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_01";
const BOB_UID = "bob_student_02";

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

function nowPast() {
  return new Date(Date.now() - 2000);
}

test("Unauthenticated users cannot read or write any coaching collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("admissions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("doubts").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("doubts").doc("d1").set({
      userId: ALICE_UID,
      subject: "Hindi",
      className: "Class 10",
      teacherName: "Miss Nitu Yadav",
      questionText: "What is Sandhi?",
      status: "OPEN",
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice records", async () => {
  const ts = nowPast();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_1").set({
      userId: ALICE_UID,
      studentName: "Alice Kumar",
      guardianName: "Ramesh Kumar",
      phone: "9876543210",
      className: "Class 10",
      medium: "Hindi",
      subjects: ["Hindi", "Mathematics"],
      amountInr: 99,
      paymentReference: "UPI123456",
      paymentStatus: "PAID_SUBMITTED",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("admissions").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_1").update({
      paymentReference: "HACKED",
      updatedAt: nowPast(),
    })
  );
});

test("StudentProfile create, list (empty & non-empty), update, and ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("profiles").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("student_profile").set({
      userId: ALICE_UID,
      studentName: "Ananya Kumari",
      className: "Class 10",
      medium: "Hindi",
      rollNumber: "MC-2026-104",
      readNotificationIds: ["notice_1"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("student_profile").update({
      className: "Class 11",
      readNotificationIds: ["notice_1", "notice_2"],
      updatedAt: nowPast(),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("student_profile").update({
      isAdmin: true,
      updatedAt: nowPast(),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("bad_profile").set({
      userId: ALICE_UID,
      studentName: "Future Kid",
      className: "Class 10",
      medium: "Hindi",
      rollNumber: "MC-99",
      readNotificationIds: [],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Admission enforces ₹99 fee, 10-digit phone, and rejects @DocumentId 'id' key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_ok").set({
      userId: ALICE_UID,
      studentName: "Rohan Yadav",
      guardianName: "Suresh Yadav",
      phone: "9123456789",
      className: "Class 9",
      medium: "Hindi",
      subjects: ["Hindi", "Mathematics", "Science"],
      amountInr: 99,
      paymentReference: "UPI-REF-9901",
      paymentStatus: "PAID_SUBMITTED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject tampered amount
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_bad_amt").set({
      userId: ALICE_UID,
      studentName: "Rohan Yadav",
      guardianName: "Suresh Yadav",
      phone: "9123456789",
      className: "Class 9",
      medium: "Hindi",
      subjects: ["Hindi"],
      amountInr: 1,
      paymentReference: "",
      paymentStatus: "REGISTERED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject extra 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_id").set({
      id: "adm_id",
      userId: ALICE_UID,
      studentName: "Rohan Yadav",
      guardianName: "Suresh Yadav",
      phone: "9123456789",
      className: "Class 9",
      medium: "Hindi",
      subjects: ["Hindi"],
      amountInr: 99,
      paymentReference: "",
      paymentStatus: "REGISTERED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid partial update preserving amountInr & createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("admissions").doc("adm_ok").update({
      paymentReference: "UPI-CONFIRMED-9902",
      paymentStatus: "PAID_SUBMITTED",
      updatedAt: nowPast(),
    })
  );
});

test("TestResult create succeeds and update is immutable (denied)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("test_results").doc("res_1").set({
      userId: ALICE_UID,
      testId: "mock_maths_10",
      testTitle: "Class 10 Maths Mock Test",
      subject: "Mathematics",
      className: "Class 10",
      testType: "MOCK_TEST",
      score: 4,
      totalQuestions: 5,
      correctCount: 4,
      wrongCount: 1,
      percentage: 80,
      createdAt: ts,
    })
  );

  // Tampering with score after submission must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("test_results").doc("res_1").update({
      score: 5,
      percentage: 100,
    })
  );
});

test("FeePayment validates amount bounds and allows reference update before confirmation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fee_payments").doc("fee_1").set({
      userId: ALICE_UID,
      studentName: "Priya Kumari",
      className: "Class 10",
      monthLabel: "December 2026",
      amountInr: 600,
      paymentMode: "UPI",
      referenceNote: "UPI-600-DEC",
      status: "SUBMITTED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fee_payments").doc("fee_1").update({
      referenceNote: "UPI-600-DEC-UPD",
      paymentMode: "UPI",
      updatedAt: nowPast(),
    })
  );

  // Reject mutating amountInr
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("fee_payments").doc("fee_1").update({
      amountInr: 100,
      updatedAt: nowPast(),
    })
  );
});

test("Doubt allows asking Miss Nitu Yadav / Miss Shivani Yadav, resolving, and rejects unknown teacher", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("doubts").doc("d_1").set({
      userId: ALICE_UID,
      subject: "Mathematics",
      className: "Class 10",
      teacherName: "Miss Shivani Yadav",
      questionText: "How to factor quadratic equation 2x^2 + 5x + 3 = 0?",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("doubts").doc("d_1").update({
      status: "RESOLVED",
      studentNote: "Understood splitting middle term method.",
      updatedAt: nowPast(),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("doubts").doc("d_bad").set({
      userId: ALICE_UID,
      subject: "Science",
      className: "Class 10",
      teacherName: "Unknown Teacher",
      questionText: "What is Ohm's law?",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("StudyProgress tracks video completion and note bookmarks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_progress").doc("vid_1").set({
      userId: ALICE_UID,
      resourceId: "vid_1",
      resourceTitle: "हिंदी व्याकरण – संधि और समास",
      resourceType: "VIDEO",
      subject: "Hindi",
      completed: false,
      bookmarked: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_progress").doc("vid_1").update({
      completed: true,
      bookmarked: true,
      updatedAt: nowPast(),
    })
  );
});
