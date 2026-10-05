/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;

public record FaqLabelAssignmentCommand(@Nonnull FaqIdExt faqId, @Nonnull LabelIdExt labelId) {

  public FaqLabelAssignmentCommand {
    Objects.requireNonNull(faqId);
    Objects.requireNonNull(labelId);
  }
}
