/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.persistence;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class PostgresUtils {

  private final EntityManager em;

  @Inject
  public PostgresUtils(@Nonnull EntityManager em) {
    this.em = em;
  }

  public void cleanupDatabase() {
    em.createNativeQuery("TRUNCATE TABLE " + getTables() + " RESTART IDENTITY CASCADE")
        .executeUpdate();
  }

  @Nonnull
  private String getTables() {
    List<?> tables = em.createNativeQuery("""
                    SELECT tablename
                    FROM pg_tables
                    WHERE schemaname = 'public'
        """).getResultList();
    return tables.stream()
        .map(Object::toString)
        .map(t -> "public." + t)
        .collect(Collectors.joining(", "));
  }
}
