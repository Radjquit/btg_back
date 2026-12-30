package src.appname.logging;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.awaitility.Awaitility.await;

import ch.qos.logback.classic.Logger;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDate;
import java.util.zip.GZIPInputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.context.annotation.Configuration;

/** The logs are saved in a file, with a new one each day and 10 days kept. */
class LogFileTest {

  @TempDir private Path folder;
  private Path file;

  /** Reads application.yaml and sets up the logs like the real application, without the rest. */
  @Configuration
  static class EmptyApplication {}

  @BeforeEach
  void chooseFile() {
    file = folder.resolve("back.log");
    // Without this, a context left open by another test class keeps its own logging settings.
    LoggingSystem.get(getClass().getClassLoader()).cleanUp();
  }

  /** The logging system is shared by all the tests: this closes the file and removes it. */
  @AfterEach
  void restoreConsoleOnly() {
    startWithoutFile();
  }

  @Test
  void logs_noFileConfigured_onlyGoToTheConsole() {
    startWithoutFile();

    assertThat(rootLogger().getAppender("CONSOLE").isStarted()).isTrue();
    assertThat(rootLogger().getAppender("FILE")).isNull();
  }

  @Test
  void logs_fileConfigured_areInTheFile() {
    start(file);

    log("a message");

    assertThat(file).content().contains("a message");
  }

  @Test
  void archives_olderThanTenDays_areDeleted() throws IOException {
    Path tenDaysOld = createArchive(10);
    Path elevenDaysOld = createArchive(11);

    start(file);
    log("a message");

    await().untilAsserted(() -> assertThat(elevenDaysOld).doesNotExist());
    assertThat(tenDaysOld).exists();
  }

  @Test
  void logFile_ofThePreviousDay_isCompressed() throws IOException {
    Files.writeString(file, "yesterday\n");
    Files.setLastModifiedTime(file, FileTime.from(Instant.now().minus(1, DAYS)));

    start(file);
    log("today");

    Path archive = archive(1);
    await()
        .ignoreExceptions() // The archive doesn't exist yet, or is still being written.
        .untilAsserted(() -> assertThat(unzip(archive)).isEqualTo("yesterday\n"));
    assertThat(file).content().contains("today").doesNotContain("yesterday");
  }

  @Test
  void application_folderNotWritable_stillStarts() throws IOException {
    // A file where a folder is expected: nobody can write there, not even root.
    Path notAFolder = Files.createFile(folder.resolve("not-a-folder"));

    assertThatCode(() -> start(notAFolder.resolve("back.log"))).doesNotThrowAnyException();
    assertThat(rootLogger().getAppender("CONSOLE").isStarted()).isTrue();
  }

  private void start(Path logFile) {
    run("--logging.file.name=" + logFile);
  }

  private void startWithoutFile() {
    run();
  }

  private void run(String... arguments) {
    new SpringApplicationBuilder(EmptyApplication.class)
        .web(WebApplicationType.NONE)
        .run(arguments)
        .close();
  }

  private Logger rootLogger() {
    return (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
  }

  private void log(String message) {
    LoggerFactory.getLogger(LogFileTest.class).info(message);
  }

  private Path createArchive(int daysAgo) throws IOException {
    return Files.createFile(archive(daysAgo));
  }

  private Path archive(int daysAgo) {
    return folder.resolve("back.log." + LocalDate.now().minusDays(daysAgo) + ".0.gz");
  }

  private String unzip(Path archive) throws IOException {
    try (InputStream content = new GZIPInputStream(Files.newInputStream(archive))) {
      return new String(content.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
