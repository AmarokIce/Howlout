package club.someoneice.howlout;

import club.someoneice.howlout.event.RequestEvent;
import com.google.common.base.Predicate;
import com.google.common.collect.ImmutableMap;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import java.io.Console;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * @author Amaruq Illaujaq
 */
public final class ProjectMain {
  public static final EventBus EVENT_BUS = new EventBus();
  static final Logger LOGGER = LogManager.getLogger("howlout");
  static final ImmutableMap<String, Predicate<String>> COMMANDS = ImmutableMap.of();

  public static void main(final String[] args) {
    LOGGER.info("HowlOut starting...");

    ProjectConfig.INSTANCE.load();
    ManagerUsers.loadUser();

    final HandlerServer server = new HandlerServer();
    final ScheduledExecutorService ses = new ScheduledThreadPoolExecutor(1);
    
    HandlerCore.checkMailbox();
    server.start();
    ses.schedule(HandlerCore::checkMailbox, ProjectConfig.INSTANCE.REFRESH_TIME, TimeUnit.MINUTES);
    EVENT_BUS.register(new ProjectMain());

    // TODO Plugin system.

    final Console console = System.console();
    while (handleCommand(console.readLine())) {
      pass();
    }
  }

  private static boolean handleCommand(final String cmd) {
    if (Objects.equals(cmd, "stop")) {
      return false;
    }

    final Optional<Predicate<String>> sup = Optional.ofNullable(COMMANDS.get(cmd.split(" ")[0]));
    return sup.orElse(it -> true).test(cmd);
  }

  private static void pass() {}

  @Subscribe
  public void addUserRequest(final RequestEvent.Add event) {
    if (event.getEmail().isEmpty()) {
      ProjectMain.LOGGER.error("Can't add an user with empty email!");
      return;
    }

    ManagerUsers.addUser(event.getEmail(), event.getName());
  }

  @Subscribe
  public void removeUserRequest(final RequestEvent.Remove event) {
    if (event.getEmail().isEmpty()) {
      ProjectMain.LOGGER.error("Can't remove an user with empty email!");
      return;
    }

    ManagerUsers.removeUser(event.getEmail());
  }
}
