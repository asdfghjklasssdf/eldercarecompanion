package com.example.eldercarecompanion;

import android.util.Log;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;


public class EmailSender {

    public static void sendEmail(String toEmail, String name, String status, Appointment appt) {
        final String fromEmail = "helpeldercare@gmail.com"; // replace with your Gmail
        final String password = "dmtw svuk qfyi wdst"; // must be an app password (not Gmail login)

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.debug", "true"); // log protocol

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Appointment " + status);

            String msg = "Dear " + name + ",\n\nYour appointment with Dr. " + appt.doctor +
                    " on " + appt.date + " at " + appt.time + " has been " + status.toUpperCase() +
                    ".\n\nRegards,\nElderCare Team";

            message.setText(msg);
            Transport.send(message);

            Log.d("EmailSender", "✅ Email sent to " + toEmail);
        } catch (MessagingException e) {
            Log.e("EmailSender", "❌ Email send failed: " + e.getMessage(), e);
        }
    }
}
