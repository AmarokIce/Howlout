package club.someoneice.howlout.event;

/**
 * @author Amaruq Illaujaq
 */
public class RequestEvent {
  private RequestEvent() {}

  public static class Add {
    private String email;
    private String name;

    public Add(final String email) {
      this.email = this.name = email;
    }

    public Add(final String email, final String name) {
      this.email = email;
      this.name = name;
    }

    public String getEmail() {
      return email;
    }

    public void setEmail(final String email) {
      this.email = email;
    }

    public String getName() {
      return name;
    }

    public void setName(final String name) {
      this.name = name;
    }
  }

  public static class Remove {
    private String email;

    public Remove(final String email) {
      this.email = email;
    }

    public String getEmail() {
      return email;
    }

    public void setEmail(final String email) {
      this.email = email;
    }
  }
}
