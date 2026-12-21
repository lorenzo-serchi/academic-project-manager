/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;

public record FaqLabelAssignmentCommand(@Nonnull FaqIdExt faqId, @Nonnull LabelIdExt labelId) {

  public FaqLabelAssignmentCommand {
    Objects.requireNonNull(faqId);
    Objects.requireNonNull(labelId);
  }
}
