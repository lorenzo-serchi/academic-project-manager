/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicUrgencyDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;

@ApplicationScoped
public class TopicUrgencyMapper {

  public @Nonnull TopicUrgencyDto toDto(@Nonnull TopicUrgency urgency) {
    return switch (urgency) {
      case HIGH -> TopicUrgencyDto.HIGH;
      case NORMAL -> TopicUrgencyDto.NORMAL;
      case LOW -> TopicUrgencyDto.LOW;
    };
  }

  public @Nonnull TopicUrgency toDomain(@Nonnull TopicUrgencyDto urgencyDto) {
    return switch (urgencyDto) {
      case HIGH -> TopicUrgency.HIGH;
      case NORMAL -> TopicUrgency.NORMAL;
      case LOW -> TopicUrgency.LOW;
    };
  }
}
