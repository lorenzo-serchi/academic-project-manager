/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.ws.rs.Produces;
import java.time.Clock;
import java.time.ZoneOffset;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;

public class TestClockProducer {

  @Produces
  @ApplicationScoped
  @Alternative
  @Priority(1)
  Clock clock() {
    return Clock.fixed(FakeInstant.NOW, ZoneOffset.UTC);
  }
}
