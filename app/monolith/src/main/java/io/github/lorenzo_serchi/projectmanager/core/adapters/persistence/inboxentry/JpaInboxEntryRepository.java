/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.inboxentry;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.InboxEntryQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.InboxEntryEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry_;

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
