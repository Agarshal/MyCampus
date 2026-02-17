const nodemailer = require("nodemailer");
const {defineString} = require("firebase-functions/params");

// Define parameters
const EMAIL_USER = defineString("EMAIL_USER");
const EMAIL_PASS = defineString("EMAIL_PASS");

// Transporter
const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: EMAIL_USER.value(),
    pass: EMAIL_PASS.value(),
  },
});

module.exports = async function sendEmail(to, subject, text) {
  await transporter.sendMail({
    from: `"MyCampus" <${EMAIL_USER.value()}>`,
    to,
    subject,
    text,
  });
};
