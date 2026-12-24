package club.someoneice.howlout;

import club.someoneice.json.JSON;
import club.someoneice.json.Nodes;
import club.someoneice.json.node.JsonNode;
import club.someoneice.json.node.MapNode;
import club.someoneice.json.processor.Json5Builder;
import com.google.common.io.Files;
import java.io.File;
import java.io.IOException;
import javax.annotation.Nonnegative;
import javax.annotation.Nonnull;

/**
 * @author Amaruq Illaujaq
 */
public final class ProjectConfig {
  public static final ProjectConfig INSTANCE;

  static {
    INSTANCE = new ProjectConfig();
  }

  @Nonnull private final File configFile;

  @Nonnegative public int SERVER_PORT = 7000;
  @Nonnegative public int REFRESH_TIME = 5;

  public String USER_EMAIL;
  public String USER_PASSWORD;

  public String INBOX_HOST;
  public int INBOX_PORT;
  public boolean SSL = true;

  public String POST_HOST;
  public int POST_PORT;

  private ProjectConfig() {
    this.configFile = new File("./howlout.json5");
  }

  void load() {
    this.init();

    final MapNode node = JSON.json5.parse(this.configFile).asMapNodeOrEmpty();
    if (node.isEmpty()) {
      this.save();
      return;
    }

    this.SERVER_PORT =
        node.get("Server Port")
            .asTypeOrElse(JsonNode.NodeType.Int, () -> Nodes.asInt(7000))
            .getObj();
    this.REFRESH_TIME =
        node.get("Mail Refreshing Time")
            .asTypeOrElse(JsonNode.NodeType.Int, () -> Nodes.asInt(5))
            .getObj();

    this.USER_EMAIL =
        node.get("User E-Mail").asTypeNodeOrThrow(JsonNode.NodeType.String).toString();
    this.USER_PASSWORD =
        node.get("User Password").asTypeNodeOrThrow(JsonNode.NodeType.String).toString();

    this.INBOX_HOST =
        node.get("Mail Inbox Host").asTypeNodeOrThrow(JsonNode.NodeType.String).toString();
    this.INBOX_PORT =
        node.get("Mail Inbox Port")
            .asTypeOrElse(JsonNode.NodeType.Int, () -> Nodes.asInt(993))
            .getObj();
    this.SSL =
        node.get("SSL")
            .asTypeOrElse(JsonNode.NodeType.Boolean, () -> Nodes.asBoolean(true))
            .getObj();

    POST_HOST = node.get("Mail Post Host").asTypeNodeOrThrow(JsonNode.NodeType.String).toString();
    POST_PORT =
        node.get("Mail Post Port")
            .asTypeOrElse(JsonNode.NodeType.Int, () -> Nodes.asInt(587))
            .getObj();

    this.SERVER_PORT = Math.abs(this.SERVER_PORT);
    this.REFRESH_TIME = Math.abs(this.REFRESH_TIME);
    this.INBOX_PORT = Math.abs(this.INBOX_PORT);
    this.POST_PORT = Math.abs(this.POST_PORT);
  }

  void save() {
    final Json5Builder builder = Json5Builder.create();
    builder
        .createObjectBean()
        .addNote("服务器端口（默认：7000）")
        .put("Server Port", Nodes.asInt(this.SERVER_PORT))
        .enterLine()
        .addNote("服务器收件频率，分钟为单位（默认：5）")
        .put("Mail Refreshing Time", Nodes.asInt(this.REFRESH_TIME))
        .enterLine()
        .addNote("用户邮箱与密码")
        .put("User E-Mail", Nodes.asString(this.USER_EMAIL))
        .put("User Password", Nodes.asString(this.USER_PASSWORD))
        .enterLine()
        .addNote("收信服务器")
        .put("Mail Inbox Host", Nodes.asString(this.INBOX_HOST))
        .put("Mail Inbox Port", Nodes.asInt(this.INBOX_PORT))
        .put("SSL", Nodes.asBoolean(this.SSL))
        .enterLine()
        .addNote("发信服务器")
        .put("Mail Post Host", Nodes.asString(this.POST_HOST))
        .put("Mail Post Port", Nodes.asInt(this.POST_PORT));

    final String dat = builder.build();
    try {
      Files.write(dat.getBytes(), this.configFile);
    } catch (final IOException e) {
      ProjectMain.LOGGER.error("Can't create config, will used default value.", e);
    }
  }

  void init() {
    final boolean flagIsExists = this.configFile.exists();
    final boolean flagIsFile = flagIsExists && this.configFile.isFile();
    if (flagIsFile) {
      return;
    }

    try {
      if (!this.configFile.createNewFile()) {
        throw new RuntimeException("The file howlout.json5 is ready!");
      }
      ProjectMain.LOGGER.warn("Please modified the config file.");
      throw new RuntimeException("Please modified the config file.");
    } catch (final IOException e) {
      throw new RuntimeException(e);
    }
  }
}
