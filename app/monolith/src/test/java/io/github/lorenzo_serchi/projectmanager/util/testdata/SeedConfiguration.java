package io.github.lorenzo_serchi.projectmanager.util.testdata;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@ConfigProperties(prefix = "seeding")
public class SeedConfiguration {

  private static final String DEFAULT_USERS_COUNT = "1000";

  @Inject
  @ConfigProperty(name = "users.count", defaultValue = DEFAULT_USERS_COUNT)
  private int usersCount;

  public int usersCount() {
    return usersCount;
  }
}
