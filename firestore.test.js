const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "customer_001";
const PROVIDER_UID = "provider_002";
const OTHER_UID = "other_003";
const OWNER_UID = "owner_fubsy";
const OWNER_EMAIL = "fubsypoint@gmail.com";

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

const nowPast = () => new Date(Date.now() - 2000);

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("categories").get());
  await assertFails(db.collection("services").where("active", "==", true).get());
  await assertFails(db.collection("users").doc(CUSTOMER_UID).get());
  await assertFails(db.collection("bookings").where("customerId", "==", CUSTOMER_UID).get());
});

test("Customer registration blocks role escalation; owner email must be verified", async () => {
  const ts = nowPast();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID, { email: "cust@example.com", email_verified: true }).firestore();

  // Valid customer create
  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      fullName: "Asha Mehta",
      email: "cust@example.com",
      phone: "9876543210",
      city: "Mumbai",
      role: "CUSTOMER",
      providerStatus: "NONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Spoofed unverified owner email must fail admin access
  const spoofDb = testEnv.authenticatedContext("spoof_1", { email: OWNER_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofDb.collection("users").get());

  // Customer cannot self-assign ADMIN
  await assertFails(
    custDb.collection("users").doc(CUSTOMER_UID).update({
      role: "ADMIN",
      updatedAt: nowPast(),
    })
  );

  // Verified owner can read all users
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(ownerDb.collection("users").get());
});

test("Provider application approval & service listing rules", async () => {
  const ts = nowPast();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true }).firestore();
  const provDb = testEnv.authenticatedContext(PROVIDER_UID, { email: "prov@example.com", email_verified: true }).firestore();

  await assertSucceeds(
    ownerDb.collection("categories").doc("cat_photo").set({
      name: "Photography Studio",
      description: "Cyclorama & editorial lighting setups",
      iconKey: "photo",
      sortOrder: 1,
      startingPrice: 1500,
      active: true,
      featured: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Provider registers as PENDING
  await assertSucceeds(
    provDb.collection("users").doc(PROVIDER_UID).set({
      userId: PROVIDER_UID,
      fullName: "Kabir Studio",
      email: "prov@example.com",
      role: "PROVIDER",
      providerStatus: "PENDING",
      businessName: "Kabir Lens Lab",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Unapproved provider cannot publish services
  await assertFails(
    provDb.collection("services").doc("svc_1").set({
      providerId: PROVIDER_UID,
      providerName: "Kabir Lens Lab",
      categoryId: "cat_photo",
      categoryName: "Photography Studio",
      title: "Daylight Loft",
      description: "Full cyclorama wall with strobes",
      pricePerHour: 2200,
      capacity: 10,
      location: "Bandra, Mumbai",
      active: true,
      featured: false,
      rating: 4.9,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner approves provider
  await assertSucceeds(
    ownerDb.collection("users").doc(PROVIDER_UID).update({
      providerStatus: "APPROVED",
      updatedAt: nowPast(),
    })
  );

  // Approved provider can publish service
  await assertSucceeds(
    provDb.collection("services").doc("svc_1").set({
      providerId: PROVIDER_UID,
      providerName: "Kabir Lens Lab",
      categoryId: "cat_photo",
      categoryName: "Photography Studio",
      title: "Daylight Loft",
      description: "Full cyclorama wall with strobes",
      pricePerHour: 2200,
      capacity: 10,
      location: "Bandra, Mumbai",
      active: true,
      featured: false,
      rating: 4.9,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );

  // Query alignment check: filtered active query succeeds; unfiltered fails for non-admin
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  await assertSucceeds(custDb.collection("services").where("active", "==", true).get());
  await assertFails(custDb.collection("services").get());
});

test("Booking isolation, status transitions & payments", async () => {
  const ts = nowPast();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const provDb = testEnv.authenticatedContext(PROVIDER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    custDb.collection("bookings").doc("bk_100").set({
      bookingCode: "FP-1001",
      customerId: CUSTOMER_UID,
      customerName: "Asha Mehta",
      providerId: PROVIDER_UID,
      providerName: "Kabir Lens Lab",
      serviceId: "svc_1",
      serviceTitle: "Daylight Loft",
      categoryId: "cat_photo",
      categoryName: "Photography Studio",
      bookingDate: "2026-12-30",
      timeSlot: "10:00 AM - 12:00 PM",
      hours: 2,
      totalAmount: 4400,
      status: "PENDING",
      paymentStatus: "UNPAID",
      paymentMethod: "UPI",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user cannot read booking
  await assertFails(otherDb.collection("bookings").doc("bk_100").get());

  // Provider confirms booking
  await assertSucceeds(
    provDb.collection("bookings").doc("bk_100").update({
      status: "CONFIRMED",
      updatedAt: nowPast(),
    })
  );

  // Customer marks booking paid via checkout
  await assertSucceeds(
    custDb.collection("bookings").doc("bk_100").update({
      paymentStatus: "PAID",
      paymentMethod: "CARD",
      updatedAt: nowPast(),
    })
  );

  // Provider completes booking (terminal state)
  await assertSucceeds(
    provDb.collection("bookings").doc("bk_100").update({
      status: "COMPLETED",
      updatedAt: nowPast(),
    })
  );

  // Terminal state lock prevents customer cancellation after COMPLETED
  await assertFails(
    custDb.collection("bookings").doc("bk_100").update({
      status: "CANCELLED",
      updatedAt: nowPast(),
    })
  );
});

test("Departments and Franchises are restricted to verified Owner/Admin", async () => {
  const ts = nowPast();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true }).firestore();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("departments").doc("dept_ops").set({
      name: "Digital Services Ops",
      headName: "Main Owner",
      description: "Handles NSDL, Gov Apps & Document studios",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(custDb.collection("departments").get());

  await assertSucceeds(
    ownerDb.collection("franchises").doc("fr_kol01").set({
      code: "FP-WB-001",
      name: "Fubsy Point Kolkata Hub",
      ownerName: "Subham Roy",
      city: "Kolkata",
      state: "West Bengal",
      phone: "9876501234",
      status: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(custDb.collection("franchises").get());
});

test("SystemBackups and ErrorLogs enforce strict admin read and user-scoped logging", async () => {
  const ts = nowPast();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true }).firestore();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  // Customer cannot create or read cloud backups
  await assertFails(custDb.collection("systemBackups").get());
  await assertFails(
    custDb.collection("systemBackups").doc("bk_1").set({
      createdByUid: CUSTOMER_UID,
      createdByEmail: "cust@example.com",
      summary: "Unauthorized",
      itemCount: 1,
      payloadJson: '{"platform":"FUBSY_POINT","version":1}',
      createdAt: ts,
    })
  );

  // Owner can create and read backups
  await assertSucceeds(
    ownerDb.collection("systemBackups").doc("bk_1").set({
      createdByUid: OWNER_UID,
      createdByEmail: OWNER_EMAIL,
      summary: "32 studios backup",
      itemCount: 33,
      payloadJson: '{"platform":"FUBSY_POINT","version":1}',
      createdAt: ts,
    })
  );
  await assertSucceeds(ownerDb.collection("systemBackups").get());

  // Customer can log own diagnostic error, cannot read others or spoof userId
  await assertSucceeds(
    custDb.collection("errorLogs").doc("err_1").set({
      userId: CUSTOMER_UID,
      source: "AiOcr",
      severity: "WARN",
      message: "Image decoding failed",
      context: "CustomerExplore",
      createdAt: ts,
    })
  );
  await assertFails(
    custDb.collection("errorLogs").doc("err_2").set({
      userId: OTHER_UID,
      source: "AiOcr",
      severity: "ERROR",
      message: "Spoofed log",
      context: "",
      createdAt: ts,
    })
  );
  await assertFails(custDb.collection("errorLogs").get());
  await assertSucceeds(ownerDb.collection("errorLogs").get());
});
