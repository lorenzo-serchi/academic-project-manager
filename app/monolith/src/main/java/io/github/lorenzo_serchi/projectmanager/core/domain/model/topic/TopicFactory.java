/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public final class TopicFactory extends DomainModelFactory {

  private TopicFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * task}.
   */
  public static @Nonnull Topic.Builder newTopicBuilder(
      @Nonnull Assignment assignment,
      @Nonnull TopicTitle title,
      @Nonnull TopicBody body,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return Topic.newBuilder(TopicIdExt.of(randomId()), assignment, title, body, creator, now);
  }
}
