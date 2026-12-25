package club.someoneice.howlout;

import club.someoneice.json.JSON;
import club.someoneice.json.Nodes;
import club.someoneice.json.node.MapNode;
import club.someoneice.json.processor.JsonBuilder;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.io.Files;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;

/**
 * @author Amaruq Illaujaq
 */
public final class ManagerUsers {
  private static final Map<String, String> USERS;
  @Nonnull private static final File USER_FILE;
  static boolean DIRTY;

  static {
    USERS = Maps.newConcurrentMap();
    USER_FILE = new File("howlout.user.json5");
  }
  
  static boolean hasUser(final String email) {
    return USERS.containsKey(email);
  }

  static Map<String, String> getUsers() {
    return ImmutableMap.copyOf(USERS);
  }

  static Set<String> getUserWithoutSender(final String sender) {
    final Set<String> userList = Sets.newHashSet(USERS.keySet());
    userList.remove(sender);
    return ImmutableSet.copyOf(userList);
  }

  static void addUser(final String user, final String name) {
    USERS.put(user, name);
    markDirty();
  }

  static void removeUser(final String email) {
    USERS.remove(email);
    markDirty();
  }

  static void markDirty() {
    DIRTY = true;
  }

  static void checkOut() {
    if (!DIRTY) {
      return;
    }

    saveUser();
    DIRTY = false;
  }

  static void loadUser() {
    final MapNode node = JSON.json5.parse(USER_FILE).asMapNodeOrEmpty();
    node.forEach(it -> USERS.put(it.getKey(), it.getValue().toString()));
  }

  static void saveUser() {
    final MapNode node = new MapNode();
    USERS.forEach((key, value) -> node.put(key, Nodes.asString(value)));
    final String dat = JsonBuilder.prettyPrint(node);
    try {
      Files.write(dat.getBytes(), USER_FILE);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
