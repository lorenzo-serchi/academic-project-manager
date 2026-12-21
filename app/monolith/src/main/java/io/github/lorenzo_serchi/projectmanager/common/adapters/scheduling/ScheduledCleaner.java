/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.scheduling;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ScheduledCleaner {

  // TODO [production] tune frequency to load
  @Scheduled(cron = "0 0 * * *")
  public void cleanupTombstonedLabels() {
    // TODO [deletion] implement tombstoned labels cleanup
  }

  // TODO [deletion] implement cleanup job for all tombstone-able entities
}
