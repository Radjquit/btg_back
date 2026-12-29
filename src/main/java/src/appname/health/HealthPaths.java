package src.appname.health;

/** Paths of the health routes. */
public final class HealthPaths {

  public static final String HEALTH = "/actuator/health";
  public static final String LIVENESS = HEALTH + "/liveness";
  public static final String READINESS = HEALTH + "/readiness";
  public static final String READINESS_DETAILS = HEALTH + "/readiness-details";

  private HealthPaths() {}
}
