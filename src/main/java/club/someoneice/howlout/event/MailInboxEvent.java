package club.someoneice.howlout.event;

import jakarta.mail.Message;

/**
 * @author Amaruq Illaujaq
 */
public final class MailInboxEvent {
  private final String sender;
  private final Message message;
  private boolean shouldPost;

  public MailInboxEvent(final boolean shouldPost, final String sender, final Message message) {
    this.shouldPost = shouldPost;
    this.sender = sender;
    this.message = message;
  }

  public String getSender() {
    return sender;
  }

  public Message getMessage() {
    return message;
  }

  public boolean isShouldPost() {
    return shouldPost;
  }

  public void setShouldPost(final boolean shouldPost) {
    this.shouldPost = shouldPost;
  }
}
