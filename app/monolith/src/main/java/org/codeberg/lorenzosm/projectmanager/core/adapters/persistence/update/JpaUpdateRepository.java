/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.update;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.UpdateIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.UpdateRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.UpdateSpecification;

@TransactionScoped
public class JpaUpdateRepository
    extends JpaAbstractRepository<Update, UpdateIdExt, EntityLoadableField>
    implements UpdateRepository {

  @Inject
  public JpaUpdateRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaUpdateSpecificationMapper specificationMapper) {
    super(
        Update.class,
        UpdateSpecification::updateIdIs,
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
  }
}
