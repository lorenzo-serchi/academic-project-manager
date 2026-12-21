/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import jakarta.annotation.Nonnull;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request.RequestLoadableField;

public interface RequestRepository extends Repository<Request, RequestIdExt, RequestLoadableField> {

  Optional<Request> loadById(
      @Nonnull RequestIdExt requestId,
      @Nonnull EntityLoadStrategy<RequestLoadableField> loadStrategy,
      @Nonnull Map<RequestType, Set<? extends EntityLoadableField>> additionalFieldsToLoad);
}
