/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class JpaRepositoryConfigProducer {
    
  // FIXME: [portability] this uses a Quarkus specific config property name
  @Produces
  @ApplicationScoped
  public JpaRepositoryConfig produce(
      @ConfigProperty(name = "quarkus.hibernate-orm.jdbc.statement-batch-size", defaultValue = "50")
          int jdbcBatchSize) {
    return new JpaRepositoryConfig(jdbcBatchSize);
  }
}
