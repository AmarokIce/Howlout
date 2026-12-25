package club.someoneice.howlout;

import club.someoneice.howlout.event.MailInboxEvent;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.Lists;
import jakarta.mail.*;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

/**
 * @author Amaruq Illaujaq
 */
public final class HandlerCore {
  private static final Supplier<Properties> INBOX =
      Suppliers.memoize(() -> {
        final Properties config = new Properties();
        config.put("mail.imaps.host", ProjectConfig.INSTANCE.INBOX_HOST);
        config.put("mail.imaps.port", ProjectConfig.INSTANCE.INBOX_PORT);
        config.put("mail.imaps.ssl.enable", ProjectConfig.INSTANCE.SSL);
        config.put("mail.imaps.auth", true);
        config.put("mail.imaps.user", ProjectConfig.INSTANCE.USER_EMAIL);
        config.put("mail.imaps.pass", ProjectConfig.INSTANCE.USER_PASSWORD);
        return config;
      });
  
  private static final Supplier<Properties> POSTER =
      Suppliers.memoize(() -> {
        final Properties config = new Properties();
        config.put("mail.smtp.host", ProjectConfig.INSTANCE.POST_HOST);
        config.put("mail.smtp.port", ProjectConfig.INSTANCE.POST_PORT);
        config.put("mail.smtp.ssl.enable", ProjectConfig.INSTANCE.SSL);
        config.put("mail.smtp.auth", true);
        config.put("mail.smtp.user", ProjectConfig.INSTANCE.USER_EMAIL);
        config.put("mail.smtp.pass", ProjectConfig.INSTANCE.USER_PASSWORD);
        return config;
      });

  private static final Supplier<Authenticator> AUTH =
      Suppliers.memoize(() ->
          new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
              return new PasswordAuthentication(
                  ProjectConfig.INSTANCE.USER_EMAIL, ProjectConfig.INSTANCE.USER_PASSWORD);
            }
          });

  
  private static final Session INBOX_SESSION = Session.getInstance(INBOX.get(), AUTH.get());
  private static final Session POST_SESSION = Session.getInstance(POSTER.get(), AUTH.get());
  
  
  static void checkMailbox() {
    try {
      getMessage();
    } catch (final MessagingException | IOException e) {
      ProjectMain.LOGGER.error(e);
    }
  }
  
  static void sendToOther(final Message from, final String sender) throws MessagingException, IOException {
    final MimeMessage msg = new MimeMessage(POST_SESSION);
    final Set<String> users = ManagerUsers.getUserWithoutSender(sender);
    final List<Address> addresses = Lists.newArrayList();
    for (final String user : users) {
      try {
        addresses.add(InternetAddress.parse(user)[0]);
      } catch (final AddressException e) {
        ProjectMain.LOGGER.error(e);
        continue;
      }
    }
    
    msg.setSubject(from.getSubject());
    msg.setFrom(ProjectConfig.INSTANCE.USER_EMAIL);
    msg.setRecipients(Message.RecipientType.TO, addresses.toArray(new Address[0]));
    msg.setText(from.getContent().toString());
    msg.setContent(from.getContent().toString(), "text/plain; charset=UTF-8");
    
    Transport.send(msg);
  }

  static void getMessage() throws MessagingException, IOException {
    final Store store = INBOX_SESSION.getStore("imaps");
    store.connect();
    final Folder inbox = store.getFolder("Inbox");
    final Folder mkbox = store.getFolder("MARK");

    if (!mkbox.exists()) {
      mkbox.create(Folder.HOLDS_MESSAGES);
    }

    mkbox.open(Folder.READ_WRITE);
    inbox.open(Folder.READ_WRITE);
    

    final Message msg = inbox.getMessage(1);
    if (Objects.isNull(msg)) {
      inbox.close();
      mkbox.close();
      store.close();
      return;
    }
    
    final String sender = ((InternetAddress) msg.getFrom()[0]).getAddress();
    final MailInboxEvent event = new MailInboxEvent(ManagerUsers.hasUser(sender), sender, msg);
    ProjectMain.EVENT_BUS.post(event);
    if (!event.isShouldPost()) {
      inbox.close();
      mkbox.close();
      store.close();
      return;
    }
    
    sendToOther(msg, sender);
    
    inbox.copyMessages(new Message[] { msg }, mkbox);
    
    inbox.close();
    mkbox.close();
    store.close();
  }
}
