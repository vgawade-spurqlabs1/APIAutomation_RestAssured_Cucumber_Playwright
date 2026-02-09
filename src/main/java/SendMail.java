import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class SendMail {
    public static void sendEmail(String subject, String body, boolean isHtml) throws Exception {

        // Use direct values for email and password
        String to = "sachin@newbridgefintech.com, narendra@newbridgefintech.com, nilkanth.chakar@ajackus.com";
        String cc =  "sumit.kunjir@spurqlabs.com, chandrashekhar.bora@spurqlabs.com, shital@newbridgefintech.com";
        String from = System.getenv("EMAIL_USERNAME");
        String username = System.getenv("EMAIL_USERNAME");
        String password = System.getenv("EMAIL_PASSWORD");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

        Message msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(from));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        msg.setRecipients(Message.RecipientType.CC, InternetAddress.parse(cc));
        msg.setSubject(subject);
        msg.setContent(body, isHtml ? "text/html" : "text/plain");

        Transport.send(msg);
        System.out.println("✅ Email sent successfully.");
    }
}
