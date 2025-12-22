/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;

public abstract class JpaRepositoryTest {

  protected static final JpaRepositoryConfig repositoryConfig = new JpaRepositoryConfig(50);
  private static final PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:18")
          .withDatabaseName("testdb")
          .withUsername("testuser")
          .withPassword("testpass")
          .withExposedPorts(5432)
          .waitingFor(
              Wait.forSuccessfulCommand("pg_isready -q -U testuser -d testdb -h localhost"));
  private static EntityManagerFactory emf;

  static {
    postgres.start();
  }

  protected EntityManager em;

  @BeforeAll
  static void setupEmf() {
    Map<String, Object> props = new HashMap<>();
    props.put("jakarta.persistence.jdbc.driver", postgres.getDriverClassName());
    props.put("jakarta.persistence.jdbc.url", postgres.getJdbcUrl());
    props.put("jakarta.persistence.jdbc.user", postgres.getUsername());
    props.put("jakarta.persistence.jdbc.password", postgres.getPassword());
    props.put("jakarta.persistence.schema-generation.database.action", "drop-and-create");
    props.put(
        "hibernate.physical_naming_strategy",
        "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");
    props.put("hibernate.create_empty_composites.enabled", "true");
//    props.put(
//        "jakarta.persistence.nonJtaDataSource", getProxiedDataSource(getPGDataSource(), P6SPY));
    //    props.put("hibernate.jdbc.batch_size", repositoryConfig.jdbcBatchSize());
        props.put("hibernate.show_sql", "true");
        props.put("hibernate.format_sql", "true");
    //    props.put("hibernate.generate_statistics", "true");
    //    props.put("hibernate.order_inserts", "true");
    //    props.put("hibernate.order_updates", "true");
    emf = Persistence.createEntityManagerFactory("test", props);
  }

  private static DataSource getPGDataSource() {
    PGSimpleDataSource ds = new PGSimpleDataSource();
    ds.setUrl(postgres.getJdbcUrl());
    ds.setUser(postgres.getUsername());
    ds.setPassword(postgres.getPassword());
    return ds;
  }

  @AfterAll
  static void teardownDb() {
    emf.close();
  }

  @BeforeEach
  void setup() {
    em = emf.createEntityManager();
    PostgresUtils postgresUtils = new PostgresUtils(em);

    // cleanup database
    em.getTransaction().begin();
    postgresUtils.cleanupDatabase();
    em.getTransaction().commit();

    // initialize test
    em.getTransaction().begin();
    init();
    em.getTransaction().commit();

    em.clear();

    // begin test transaction
    em.getTransaction().begin();
  }

  @AfterEach
  void close() {
    // end test transaction and rollback changes made
    if (em.getTransaction().isActive()) {
      em.getTransaction().rollback();
    }
    em.close();
  }

  protected abstract void init();
}
