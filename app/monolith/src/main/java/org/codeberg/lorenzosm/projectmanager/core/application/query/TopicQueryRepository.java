/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.HeadlineOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TopicEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic;

public interface TopicQueryRepository
    extends QueryRepository<Topic, TopicEntityDto, TopicListQuery> {

  int DEFAULT_BODY_SUMMARY_CUTOFF = 250;
  HeadlineOptions DEFAULT_BODY_HEADLINE_OPTIONS = HeadlineOptions.ofDefault();
}
