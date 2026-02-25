const admin = require("firebase-admin");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const { getFirestore } = require("firebase-admin/firestore");
const nodemailer = require("nodemailer");

admin.initializeApp();
const db = getFirestore();

/* ==========================================
   EMAIL CONFIG
========================================== */

const EMAIL_USER = "mycampus.reminder@gmail.com";
const EMAIL_PASS = "kuoygpvousdalmzv";

const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: EMAIL_USER,
    pass: EMAIL_PASS,
  },
});

/* ==========================================
   HELPER: SEND EMAIL
========================================== */

async function sendEmail(to, subject, text) {
  await transporter.sendMail({
    from: `"MyCampus" <${EMAIL_USER}>`,
    to,
    subject,
    text,
  });
}

/* ==========================================
   MAIN REMINDER SYSTEM
========================================== */

exports.checkReminders = onSchedule(
  {
    schedule: "every 5 minutes",
    timeZone: "Asia/Kolkata",
  },
  async () => {
    console.log("Running reminder check...");

    // ✅ IST time logic (UNCHANGED)
    const indiaTime = new Date(
      new Date().toLocaleString("en-US", { timeZone: "Asia/Kolkata" })
    );

    const today = indiaTime.toISOString().split("T")[0];

    const tomorrowDate = new Date(indiaTime);
    tomorrowDate.setDate(indiaTime.getDate() + 1);
    const tomorrow = tomorrowDate.toISOString().split("T")[0];

    const currentHour = indiaTime.getHours();
    const currentMinute = indiaTime.getMinutes();

    console.log("IST Today:", today);
    console.log("IST Tomorrow:", tomorrow);
    console.log("IST Time:", currentHour + ":" + currentMinute);

    const eventsSnapshot = await db.collection("events").get();
    const usersSnapshot = await db.collection("users").get();

    for (const doc of eventsSnapshot.docs) {
      const event = doc.data();

      if (!event.visibleTo || event.visibleTo.length === 0) continue;

      /* ====================================
         1️⃣ DAY BEFORE 5 PM REMINDER
      ==================================== */

      if (
        event.date === tomorrow &&
        currentHour === 17 &&
        currentMinute < 5 &&
        event.dayReminderSent === false
      ) {
        console.log("Sending day reminder for:", event.title);

        for (const userDoc of usersSnapshot.docs) {
          const user = userDoc.data();

          if (!user.role) continue;
          if (!event.visibleTo.includes(user.role)) continue;

          try {
            // 📧 EMAIL (unchanged)
            await sendEmail(
              user.email,
              `Reminder: ${event.title}`,
              `Hi ${user.name},

Reminder that "${event.title}" is tomorrow.

Description:
${event.description}

Don't forget! 🎓`
            );

            // 📲 PUSH (NEW - Added safely)
            if (user.fcmToken) {
              await admin.messaging().send({
                token: user.fcmToken,
                notification: {
                  title: "MyCampus Reminder",
                  body: `${event.title} is tomorrow`,
                },
              });
            }

          } catch (e) {
            console.error("Day reminder failed:", e);
          }
        }

        await doc.ref.update({ dayReminderSent: true });
      }

      /* ====================================
         2️⃣ EVENT DAY 8 AM REMINDER
      ==================================== */

      if (
        event.date === today &&
        currentHour === 8 &&
        currentMinute < 5 &&
        event.morningReminderSent === false
      ) {
        console.log("Sending morning reminder for:", event.title);

        for (const userDoc of usersSnapshot.docs) {
          const user = userDoc.data();

          if (!user.role) continue;
          if (!event.visibleTo.includes(user.role)) continue;

          try {
            // 📧 EMAIL (unchanged)
            await sendEmail(
              user.email,
              `Today: ${event.title}`,
              `Hi ${user.name},

"${event.title}" is happening today.

Description:
${event.description}

Best of luck! 🎓`
            );

            // 📲 PUSH (NEW - Added safely)
            if (user.fcmToken) {
              await admin.messaging().send({
                token: user.fcmToken,
                notification: {
                  title: "MyCampus Reminder",
                  body: `${event.title} is today`,
                },
              });
            }

          } catch (e) {
            console.error("Morning reminder failed:", e);
          }
        }

        await doc.ref.update({ morningReminderSent: true });
      }
    }

    console.log("Reminder check complete");
  }
);