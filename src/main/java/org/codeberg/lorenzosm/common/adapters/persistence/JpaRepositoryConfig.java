/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

public class JpaRepositoryConfig {
  private int jdbcBatchSize;

  protected JpaRepositoryConfig(){}

  public JpaRepositoryConfig(int jdbcBatchSize) {
    this.jdbcBatchSize = jdbcBatchSize;
  }

  public int jdbcBatchSize() {
    return jdbcBatchSize;
  }
}
