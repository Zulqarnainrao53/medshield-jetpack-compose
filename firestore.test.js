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
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user denied on patients and settings", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).collection("patients").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
});

test("Owner can create/update patient and profile; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      displayName: "Dr. Alice",
      role: "Super Admin",
      themeId: "clinical_blue",
      darkMode: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("patients").doc("pat_1").set({
      patientCode: "MS-PT-1001",
      fullName: "Demo Patient",
      demo: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("patients").doc("pat_1").update({
      fullName: "Demo Patient Updated",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read and write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("patients").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("patients").doc("pat_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("patients").doc("pat_1").update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Extra ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("patients").doc("pat_2").set({
      id: "pat_2",
      patientCode: "MS-PT-1002",
      fullName: "Invalid",
      demo: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("patients").doc("pat_3").set({
      patientCode: "MS-PT-1003",
      fullName: "Future TS",
      demo: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Email scan enforces score range and classification enum", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("emailScans").doc("scan_1").set({
      senderEmail: "alert@example.test",
      subject: "Urgent login check",
      threatScore: 82,
      classification: "PHISHING",
      falsePositive: false,
      spfStatus: "Not Verified",
      dkimStatus: "Not Verified",
      dmarcStatus: "Not Verified",
      malwareStatus: "Not Verified",
      demo: true,
      createdAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("emailScans").doc("scan_bad").set({
      senderEmail: "alert@example.test",
      subject: "Bad score",
      threatScore: 150,
      classification: "SAFE",
      falsePositive: false,
      demo: false,
      createdAt: now,
    })
  );
});
