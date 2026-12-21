/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;

public record TopicFetchQuery(
    @Nonnull TopicIdExt topicId, @Nonnull TopicFetchOptions fetchOptions) {

  public TopicFetchQuery {
    Objects.requireNonNull(topicId);
    Objects.requireNonNull(fetchOptions);
  }

  public static @Nonnull TopicFetchQuery ofDefault(@Nonnull TopicIdExt topicId) {
    return new TopicFetchQuery(topicId, TopicFetchOptions.ofDefault());
  }
}
