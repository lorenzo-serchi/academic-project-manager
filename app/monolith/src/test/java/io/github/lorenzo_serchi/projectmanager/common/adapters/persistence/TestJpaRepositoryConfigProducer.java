/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Produces;

public class TestJpaRepositoryConfigProducer {

  @Produces
  @Alternative
  @ApplicationScoped
  public JpaRepositoryConfig produce() {
    return new JpaRepositoryConfig(50);
  }
}
