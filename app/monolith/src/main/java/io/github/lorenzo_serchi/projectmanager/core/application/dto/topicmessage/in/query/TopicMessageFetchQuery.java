/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;

public record TopicMessageFetchQuery(
    @Nonnull TopicMessageIdExt messageId, @Nonnull TopicMessageFetchOptions fetchOptions) {

  public TopicMessageFetchQuery {
    Objects.requireNonNull(messageId);
    Objects.requireNonNull(fetchOptions);
  }
}
