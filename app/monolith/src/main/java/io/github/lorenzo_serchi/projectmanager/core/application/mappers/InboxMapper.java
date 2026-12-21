/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out.InboxDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSubscription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.InboxDomainService;

@ApplicationScoped
public class InboxMapper {

  private final UpdateTypeMapper updateTypeMapper;

  @Inject
  public InboxMapper(
      @Nonnull UpdateTypeMapper updateTypeMapper, @Nonnull InboxDomainService inboxDomainService) {
    this.updateTypeMapper = updateTypeMapper;
  }

  /**
   * Map the provided {@code inbox} to an {@code InboxDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code inbox} is expected to be loaded with its {@code subscriptions} and {@code user}
   *       (and its {@code roles}) - if {@link InboxFetchOptionalField#SUBSCRIPTIONS SUBSCRIPTIONS}
   *       is in {@code fieldsToInclude}.
   * </ul>
   */
  public @Nonnull InboxDto toAppDto(
      @Nonnull Inbox inbox, @Nonnull Set<InboxFetchOptionalField> fieldsToInclude) {
    final var inboxDto = InboxDto.newBuilder().unseenUpdatesCount(inbox.getUnseenUpdatesCount());
    for (InboxFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case SUBSCRIPTIONS -> {
              final Set<UpdateType> activeSubscriptions =
                  inbox.getSubscriptions().stream()
                      .map(InboxSubscription::getType)
                      .collect(Collectors.toSet());
              final Set<UpdateType> disabledSubscriptions =
                  InboxDomainService.getAllowedSubscriptionsForRoles(inbox.getUser().getRoles())
                      .stream()
                      .filter(s -> !activeSubscriptions.contains(s))
                      .collect(Collectors.toSet());
              yield inboxDto
                  .activeSubscriptions(
                      activeSubscriptions.stream()
                          .map(updateTypeMapper::toDto)
                          .collect(Collectors.toSet()))
                  .disabledSubscriptions(
                      disabledSubscriptions.stream()
                          .map(updateTypeMapper::toDto)
                          .collect(Collectors.toSet()))
                  .build();
            }
          };
    }
    return inboxDto.build();
  }
}
