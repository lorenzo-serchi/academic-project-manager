/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util;

import org.assertj.core.api.Assertions;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class SeededTest {

  @BeforeAll
  static void configureAssertions() {
    Assertions.setMaxStackTraceElementsDisplayed(300);
  }

  @BeforeEach
  public void resetSeed() {
    GenerationContext.resetDefaultSeed();
  }
}
