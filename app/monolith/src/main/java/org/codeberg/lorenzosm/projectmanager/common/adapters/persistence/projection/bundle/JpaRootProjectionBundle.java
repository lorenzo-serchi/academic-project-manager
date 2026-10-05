/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.bundle;

import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListQuery;
import org.codeberg.lorenzosm.projectmanager.common.application.util.BaseCursor;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.BaseEntity;

public interface JpaRootProjectionBundle<
        E extends BaseEntity<?>,
        D extends EntityDto,
        C extends BaseCursor<?>,
        P extends JpaAbstractBaseProjection,
        F extends ListOptionalField,
        Q extends ListQuery<?, F, C>>
    extends JpaBaseProjectionBundle<E, D, C, P, F, Q, Root<E>> {}
