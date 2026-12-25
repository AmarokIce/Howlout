package club.someoneice.howlout;

import club.someoneice.howlout.event.MailInboxEvent;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.Lists;
import jakarta.mail.*;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * @author Amaruq Illaujaq
 */
public final class HandlerCore {
  private static final Supplier<Properties> INBOX =
      Suppliers.memoize(() -> {
        final Properties config = new Properties();
        config.put("mail.imap.host", ProjectConfig.INSTANCE.INBOX_HOST);
        config.put("mail.imap.port", ProjectConfig.INSTANCE.INBOX_PORT);
        config.put("mail.imap.ssl", ProjectConfig.INSTANCE.SSL);
        config.put("mail.imap.auth", true);
        config.put("mail.imap.user", ProjectConfig.INSTANCE.USER_EMAIL);
        config.put("mail.imap.pass", ProjectConfig.INSTANCE.USER_PASSWORD);
        return config;
      });
  
  private static final Supplier<Properties> POSTER =
      Suppliers.memoize(() -> {
        final Properties config = new Properties();
        config.put("mail.smtp.host", ProjectConfig.INSTANCE.POST_HOST);
        config.put("mail.smtp.port", ProjectConfig.INSTANCE.POST_PORT);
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

  static void checkMailbox() {
    try {
      final Message msg = getMessage();
      final String sender = msg.getFrom()[0].toString();
      final MailInboxEvent event = new MailInboxEvent(ManagerUsers.hasUser(sender), sender, msg);
      ProjectMain.EVENT_BUS.post(event);
      if (!event.isShouldPost()) {
        return;
      }
      
      sendToOther(msg);
    } catch (final MessagingException | IOException e) {
      return;
    }
  }
  
  static void sendToOther(final Message from) throws MessagingException, AddressException, IOException {
    final Session session = Session.getInstance(POSTER.get(), AUTH.get());
    final MimeMessage msg = new MimeMessage(session);
    final Set<String> users = ManagerUsers.getUserWithoutSender(from.getFrom()[0].toString());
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
    msg.setFrom(from.getFrom()[0]);
    msg.setRecipients(Message.RecipientType.TO, addresses.toArray(new Address[0]));
    msg.setText(from.getContent().toString());
    Transport.send(msg);
  }

  static Message getMessage() throws MessagingException {
    final Session session = Session.getInstance(INBOX.get(), AUTH.get());
    final Store store = session.getStore("imap");
    store.connect();

    final Folder inbox = store.getFolder("INBOX");
    final Folder mkbox = store.getFolder("MARK");

    if (!mkbox.exists()) {
      mkbox.create(Folder.HOLDS_MESSAGES);
    }

    mkbox.open(Folder.READ_WRITE);
    inbox.open(Folder.READ_WRITE);
    
    final Message msg = inbox.getMessage(0);
    inbox.copyMessages(new Message[] { msg }, mkbox);
    msg.setFlag(Flags.Flag.DELETED, true);
    inbox.expunge();
    
    inbox.close();
    mkbox.close();
    
    return msg;
  }
}
