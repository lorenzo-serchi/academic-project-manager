/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class PostgresUtils {

  private static final Logger log = LoggerFactory.getLogger(PostgresUtils.class);
  private final EntityManager em;

  @Inject
  PostgresUtils(@Nonnull EntityManager em) {
    this.em = em;
  }

  public void cleanupDatabase() {
    final List<String> tableNames = getTableNames();
    if (tableNames.isEmpty()) {
      log.warn("No tables found when attempting database cleanup");
    } else {
      final String tableNamesString =
          tableNames.stream().map(t -> "public." + t).collect(Collectors.joining(", "));
      em.createNativeQuery("TRUNCATE TABLE " + tableNamesString + " RESTART IDENTITY CASCADE")
          .executeUpdate();
    }
  }

  @SuppressWarnings("unchecked")
  private @Nonnull List<String> getTableNames() {
    return (List<String>)
        em.createNativeQuery(
                """
                SELECT tablename
                FROM pg_tables
                WHERE schemaname = 'public'
                """,
                String.class)
            .getResultList();
  }
}
