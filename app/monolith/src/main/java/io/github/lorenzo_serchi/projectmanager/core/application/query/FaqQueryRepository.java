/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.FaqEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;

public interface FaqQueryRepository extends QueryRepository<Faq, FaqEntityDto, FaqListQuery> {
  int DEFAULT_ANSWER_SUMMARY_CUTOFF = 300;
}
