/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector;

import jakarta.persistence.criteria.From;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;

@FunctionalInterface
public interface JpaProjector<
        E extends BaseEntity<?>,
        Q extends ListQuery<E, F, ?>,
        F extends ListOptionalField,
        P extends JpaAbstractBaseProjection>
    extends JpaBaseProjector<E, Q, F, P, From<?, E>> {}
