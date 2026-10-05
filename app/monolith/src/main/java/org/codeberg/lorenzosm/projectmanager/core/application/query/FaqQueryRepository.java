/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.FaqEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;

public interface FaqQueryRepository extends QueryRepository<Faq, FaqEntityDto, FaqListQuery> {
  int DEFAULT_ANSWER_SUMMARY_CUTOFF = 300;
}
