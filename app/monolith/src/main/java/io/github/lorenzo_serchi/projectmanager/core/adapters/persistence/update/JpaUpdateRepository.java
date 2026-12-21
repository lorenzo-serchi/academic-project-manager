/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.update;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateSpecification;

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
