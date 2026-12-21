/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence;

public class JpaRepositoryConfig {
  private int jdbcBatchSize;

  protected JpaRepositoryConfig() {}

  public JpaRepositoryConfig(int jdbcBatchSize) {
    this.jdbcBatchSize = jdbcBatchSize;
  }

  public int jdbcBatchSize() {
    return jdbcBatchSize;
  }
}
