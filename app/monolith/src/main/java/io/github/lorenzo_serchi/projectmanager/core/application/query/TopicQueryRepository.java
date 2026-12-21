/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;

public interface TopicQueryRepository
    extends QueryRepository<Topic, TopicEntityDto, TopicListQuery> {

  int DEFAULT_BODY_SUMMARY_CUTOFF = 250;
  HeadlineOptions DEFAULT_BODY_HEADLINE_OPTIONS = HeadlineOptions.ofDefault();
}
