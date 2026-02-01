/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.faq.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public record FaqEntityDto(
    @Nullable Long id,
    @Nonnull FaqId faqId,
    @Nonnull FaqQuestion question,
    @Nonnull String answerSummary,
    @Nonnull Boolean drafted,
    @Nonnull Instant createdAt,
    @Nonnull Instant modifiedAt,
    @Nonnull SpaceId spaceId,
    @Nonnull Set<LabelEntityDto> labels)
    implements EntityDto {}
