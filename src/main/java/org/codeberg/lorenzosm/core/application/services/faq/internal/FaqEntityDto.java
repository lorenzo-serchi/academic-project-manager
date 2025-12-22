/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.faq.internal;

import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public record FaqEntityDto(
    Long id,
    FaqId faqId,
    FaqQuestion question,
    String answerSummary,
    Boolean drafted,
    Instant createdAt,
    Instant modifiedAt,
    SpaceId spaceId)
    implements EntityDto {}
