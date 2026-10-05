/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq.dto.FaqCreatedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq.dto.FaqDraftedStatusChangedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq.dto.FaqEventDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq.dto.FaqTombstonedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq.dto.LabelAssignedToFaqDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq.dto.LabelRemovedFromFaqDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqCreated;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqDraftedStatusChanged;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqTombstoned;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.LabelAssignedToFaq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.LabelRemovedFromFaq;

@ApplicationScoped
public class FaqEventMapper implements DomainEventMapper<FaqIdExt, FaqEvent, FaqEventDto> {

  @Override
  public @Nonnull FaqEventDto toDto(@Nonnull FaqEvent faqEvent) {
    return switch (faqEvent) {
      case FaqCreated faqCreated -> serializeEvent(faqCreated);
      case FaqDraftedStatusChanged faqDraftedStatusChanged ->
          serializeEvent(faqDraftedStatusChanged);
      case FaqTombstoned faqTombstoned -> serializeEvent(faqTombstoned);
      case LabelAssignedToFaq labelAssignedToFaq -> serializeEvent(labelAssignedToFaq);
      case LabelRemovedFromFaq labelRemovedFromFaq -> serializeEvent(labelRemovedFromFaq);
    };
  }

  private @Nonnull FaqCreatedDto serializeEvent(@Nonnull FaqCreated faqCreated) {
    return new FaqCreatedDto(
        faqCreated.id(),
        faqCreated.timestamp(),
        faqCreated.aggregateId().toString(),
        new FaqCreatedDto.Payload(
            faqCreated.drafted(),
            faqCreated.spaceId().toString(),
            faqCreated.spaceName().getText()));
  }

  private @Nonnull FaqDraftedStatusChangedDto serializeEvent(
      @Nonnull FaqDraftedStatusChanged faqDraftedStatusChanged) {
    return new FaqDraftedStatusChangedDto(
        faqDraftedStatusChanged.id(),
        faqDraftedStatusChanged.timestamp(),
        faqDraftedStatusChanged.aggregateId().toString(),
        new FaqDraftedStatusChangedDto.Payload(faqDraftedStatusChanged.drafted()));
  }

  private @Nonnull FaqTombstonedDto serializeEvent(@Nonnull FaqTombstoned faqTombstoned) {
    return new FaqTombstonedDto(
        faqTombstoned.id(),
        faqTombstoned.timestamp(),
        faqTombstoned.aggregateId().toString(),
        new FaqTombstonedDto.Payload(faqTombstoned.drafted()));
  }

  private @Nonnull LabelAssignedToFaqDto serializeEvent(
      @Nonnull LabelAssignedToFaq labelAssignedToFaq) {
    return new LabelAssignedToFaqDto(
        labelAssignedToFaq.id(),
        labelAssignedToFaq.timestamp(),
        labelAssignedToFaq.aggregateId().toString(),
        new LabelAssignedToFaqDto.Payload(labelAssignedToFaq.labelId().toString()));
  }

  private @Nonnull LabelRemovedFromFaqDto serializeEvent(
      @Nonnull LabelRemovedFromFaq labelRemovedFromFaq) {
    return new LabelRemovedFromFaqDto(
        labelRemovedFromFaq.id(),
        labelRemovedFromFaq.timestamp(),
        labelRemovedFromFaq.aggregateId().toString(),
        new LabelRemovedFromFaqDto.Payload(labelRemovedFromFaq.labelId().toString()));
  }
}
