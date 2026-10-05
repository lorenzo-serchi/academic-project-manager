/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.inboxentry;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.InboxEntryQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.InboxEntryEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntryRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry_;

@TransactionScoped
public class JpaInboxEntryRepository
    extends JpaAbstractRepository<InboxEntry, InboxEntryId, InboxEntryLoadableField>
    implements InboxEntryRepository, InboxEntryQueryRepository {

  private final JpaInboxEntrySpecificationMapper specificationMapper;
  private final JpaInboxEntrySortRuleMapper sortRuleMapper;
  private final JpaInboxEntryProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaInboxEntryRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaInboxEntrySpecificationMapper specificationMapper,
      @Nonnull JpaInboxEntrySortRuleMapper sortRuleMapper,
      @Nonnull JpaInboxEntryProjectionBundle defaultProjectionBundle) {
    super(
        InboxEntry.class,
        InboxEntrySpecification::inboxEntryIdIs,
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public @Nonnull CursoredPage<InboxEntryEntityDto> findAll(@Nonnull InboxEntryListQuery query) {
    return jpaUtils.findAll(
        query,
        specificationMapper,
        sortRuleMapper,
        defaultProjectionBundle,
        OptionalFieldsJob.from(query).build(),
        InboxEntry.class);
  }

  @Override
  protected @Nonnull EntityGraph<InboxEntry> toEntityGraph(
      @Nonnull Set<InboxEntryLoadableField> fieldsToLoad) {
    final EntityGraph<InboxEntry> graph = em.createEntityGraph(InboxEntry.class);
    for (InboxEntryLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case INBOX -> graph.addAttributeNode(InboxEntry_.inbox);
            case UPDATE -> graph.addAttributeNode(InboxEntry_.update);
          };
    }
    return graph;
  }
}
