/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;

public record FaqFetchQuery(@Nonnull FaqIdExt faqId, @Nonnull FaqFetchOptions fetchOptions) {

  public FaqFetchQuery {
    Objects.requireNonNull(faqId);
    Objects.requireNonNull(fetchOptions);
  }

  public static @Nonnull FaqFetchQuery ofDefault(@Nonnull FaqIdExt faqId) {
    return new FaqFetchQuery(faqId, FaqFetchOptions.ofDefault());
  }
}
