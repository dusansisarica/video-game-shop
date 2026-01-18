package github.com.dusansisarica.videogameshop.service;

import github.com.dusansisarica.videogameshop.model.Discount;
import github.com.dusansisarica.videogameshop.model.User;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(User user, List<VideoGame> discountedGames, Discount discount) throws MessagingException {
        String subject = "Nova akcija ceka samo tebe!";
        StringBuilder body = new StringBuilder("Hej, [[name]]!\n\nPogledaj igre sa tvoje liste želja koje su sada na popustu:\n");
        body.append("Upravo je pocela nova akcija ").append(discount.getName()).append("\n");
        if (discountedGames.size() > 0) {
            body.append("I tvoje zeljene igrice su na popustu!").append("\n\n\n");
        }
        for (VideoGame game : discountedGames) {
            body.append("- ").append(game.getTitle())
                    .append("\n");
        }

        String email = user.getEmail();
        String content = body.toString();
        content = content.replace("[[name]]", user.getName());

        System.out.println("Sending email to " + email);
        System.out.println(body.toString());

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(email);
        helper.setSubject(subject);
        helper.setText(content);
        mailSender.send(message);

    }


    public void sendVerificationEmail(User user, String siteURL)
            throws MessagingException, UnsupportedEncodingException {
        String toAddress = user.getEmail();
        String fromAddress = "raddiplomski0@gmail.com";
        String senderName = "Moja Kompanija vuhu vau";
        String subject = "Please verify your registration";
        String content = "Hej,<br>"
                + "Molim Vas da kliknete na link ispod kako biste zavrsili registraciju:<br>"
                + "<h3><a href=\"[[URL]]\" target=\"_self\">VERIFY</a></h3>"
                + "Hvala,<br>"
                + "GameZone.";

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom(fromAddress, senderName);
        helper.setTo(toAddress);
        helper.setSubject(subject);

//        content = content.replace("[[name]]", user.getFullName());
        String verifyURL = siteURL + "/api/registration/verify?code=" + user.getVerificationCode();

        content = content.replace("[[URL]]", verifyURL);

        helper.setText(content, true);
        mailSender.send(message);

    }

    public void sendEmailWithAttachment(String to, String subject, String text, byte[] attachment, String attachmentFileName) throws MessagingException, IOException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text);

        helper.addAttachment(attachmentFileName, new ByteArrayResource(attachment));

        mailSender.send(message);
    }

    public void sendResetPasswordEmail(String email, String resetLink) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(email);
        helper.setSubject("Reset lozinke");
        helper.setText("Kliknite na sledeći link da resetujete lozinku: " + resetLink);
        mailSender.send(message);

    }

    public void sendSetPasswordEmail(String email, String token) {
        String link = "http://localhost:4050/reset-password?token=" + token;
        String subject = "Postavite lozinku za svoj nalog";
        String body = "Zdravo,\n\nVaš nalog je kreiran. Kliknite na link da postavite lozinku:\n" + link;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }


}
