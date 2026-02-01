/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;

/** Utility class to populate a database. A seed may be set in instancio.properties. */
public class AppSeeder {

  private static final JpaRepositoryConfig repositoryConfig = new JpaRepositoryConfig(50);
  private static final int SPACE_COUNT = 100;
  private static SpaceSeeder spaceSeeder;

  private static EntityManagerFactory emf;
  private static EntityManager em;

  static void setupEmf() {
    Map<String, Object> props = new HashMap<>();
    props.put("jakarta.persistence.jdbc.driver", "org.postgresql.Driver");
    props.put("jakarta.persistence.jdbc.url", "jdbc:postgresql://localhost:5432/quarkus");
    props.put("jakarta.persistence.jdbc.user", "quarkus");
    props.put("jakarta.persistence.jdbc.password", "quarkus");
    props.put("jakarta.persistence.schema-generation.database.action", "update");
    props.put("hibernate.jdbc.batch_size", repositoryConfig.jdbcBatchSize());
    props.put("hibernate.order_inserts", "true");
    props.put("hibernate.order_updates", "true");
    props.put("hibernate.jdbc.batch_versioned_data", "true");
    props.put(
        "hibernate.physical_naming_strategy",
        "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");
    props.put("hibernate.create_empty_composites.enabled", "true");
    props.put("hibernate.show_sql", "true");
    props.put("hibernate.format_sql", "true");
    emf = Persistence.createEntityManagerFactory("test", props);
    em = emf.createEntityManager();
  }

  static void closeEmf() {
    emf.close();
  }

  private static void initializeSeeders() {
    spaceSeeder = SpaceSeeder.newBuilder(em, repositoryConfig).spaceCount(SPACE_COUNT).build();
  }

  /**
   * Run this to seed the Postgres database as configured above.
   * <p>
   * There is a quirk with having to run it twice when using quarkus dev mode with drop-and-create
   * (any request made after this seeds the DB makes quarkus reload, and therefore dropping all
   * data). You may disable the drop-and-create strategy in application.yml to fix this (it's
   * under quarkus.hibernate-orm.schema-management.strategy).
   * <p>
   * The sequence generator strategy for generating IDs currently uses an allocationSize of 1
   * (because that ensures stable query counts for testing N+1 issues in integration tests). To work
   * around this, when seeding data, just change it manually on the {@code AbstractBaseEntity}
   * <Strong>in the test directory</Strong>.
   */
  public static void main(String[] args) {
    setupEmf();
    initializeSeeders();
    em.getTransaction().begin();

    spaceSeeder.createPopulatedSpaces();

    em.getTransaction().commit();
    closeEmf();
  }
}
