/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle;

import jakarta.persistence.criteria.Root;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;

public interface JpaRootProjectionBundle<
        E extends BaseEntity<?>,
        D extends EntityDto,
        C extends BaseCursor<?>,
        P extends JpaAbstractBaseProjection,
        F extends ListOptionalField,
        Q extends ListQuery<?, F, C>>
    extends JpaBaseProjectionBundle<E, D, C, P, F, Q, Root<E>> {}
