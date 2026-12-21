/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.SpacesCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.capabilities.SpaceCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.capabilities.SpaceMembershipCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.capabilities.SpaceUpdateCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilityCategory;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities.MembershipCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities.UpdateCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

@ApplicationScoped
public class SpaceCapabilitiesFactory {

  private final SpaceAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  SpaceCapabilitiesFactory(
      @Nonnull SpaceAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull SpaceCapabilitiesDto constructSpaceCapabilities(
      @Nonnull SpaceDto space,
      @Nonnull Set<SpaceCapabilityCategory> capabilityCategoriesToInclude) {
    return toDto(
        authzService.getAuthzCapabilities(
            SpaceIdExt.of(space.id()), space, capabilityCategoriesToInclude),
        Objects.requireNonNull(space.domainCapabilities()),
        capabilityCategoriesToInclude);
  }

  public @Nonnull SpaceCapabilitiesDto constructSpaceCapabilities(
      @Nonnull SpaceIdExt spaceId,
      @Nonnull SpaceCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<SpaceCapabilityCategory> capabilityCategoriesToInclude) {
    return toDto(
        authzService.getAuthzCapabilities(spaceId, null, capabilityCategoriesToInclude),
        domainCapabilities,
        capabilityCategoriesToInclude);
  }

  public @Nonnull SpacesCapabilitiesDto constructSpacesCapabilities() {
    return new SpacesCapabilitiesDto(cm.toDto(authzService.getSpaceCreationCapability()));
  }

  private @Nonnull SpaceCapabilitiesDto toDto(
      @Nonnull SpaceCapabilities<AuthzCapability> authzCapabilities,
      @Nonnull SpaceCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<SpaceCapabilityCategory> capabilityCategoriesToInclude) {
    final var spaceCapabilities = SpaceCapabilitiesDto.newBuilder();
    for (SpaceCapabilityCategory capabilityCategoryToInclude : capabilityCategoriesToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (capabilityCategoryToInclude) {
            case MEMBERSHIP ->
                spaceCapabilities.membershipCapabilities(
                    toMembershipCapabilitiesDto(
                        Objects.requireNonNull(authzCapabilities.membershipCapabilities()),
                        Objects.requireNonNull(domainCapabilities.membershipCapabilities())));
            case UPDATE ->
                spaceCapabilities.updateCapabilities(
                    toUpdateCapabilitiesDto(
                        Objects.requireNonNull(authzCapabilities.updateCapabilities()),
                        Objects.requireNonNull(domainCapabilities.updateCapabilities())));
            case LABEL ->
                spaceCapabilities.canCreateLabel(
                    cm.toDto(
                        Objects.requireNonNull(authzCapabilities.canCreateLabel()),
                        Objects.requireNonNull(domainCapabilities.canCreateLabel())));
            case TASK -> {
              spaceCapabilities.canCreateDraftedTask(
                  cm.toDto(
                      Objects.requireNonNull(authzCapabilities.canCreateDraftedTask()),
                      Objects.requireNonNull(domainCapabilities.canCreateDraftedTask())));
              yield spaceCapabilities.canCreateNonDraftedTask(
                  cm.toDto(
                      Objects.requireNonNull(authzCapabilities.canCreateNonDraftedTask()),
                      Objects.requireNonNull(domainCapabilities.canCreateNonDraftedTask())));
            }
            case TEAM ->
                spaceCapabilities.canCreateTeam(
                    cm.toDto(
                        Objects.requireNonNull(authzCapabilities.canCreateTeam()),
                        Objects.requireNonNull(domainCapabilities.canCreateTeam())));
            case ANNOUNCEMENT ->
                spaceCapabilities.canCreateAnnouncement(
                    cm.toDto(
                        Objects.requireNonNull(authzCapabilities.canCreateAnnouncement()),
                        Objects.requireNonNull(domainCapabilities.canCreateAnnouncement())));
            case FAQ ->
                spaceCapabilities.canCreateFaq(
                    cm.toDto(
                        Objects.requireNonNull(authzCapabilities.canCreateAnnouncement()),
                        Objects.requireNonNull(domainCapabilities.canCreateAnnouncement())));
          };
    }

    return spaceCapabilities.build();
  }

  private @Nonnull SpaceMembershipCapabilitiesDto toMembershipCapabilitiesDto(
      @Nonnull MembershipCapabilities<AuthzCapability> authzCapabilities,
      @Nonnull MembershipCapabilities<DomainCapability> domainCapabilities) {
    return new SpaceMembershipCapabilitiesDto(
        cm.toDto(authzCapabilities.canJoin(), domainCapabilities.canJoin()),
        cm.toDto(authzCapabilities.canRejoin(), domainCapabilities.canRejoin()),
        cm.toDto(authzCapabilities.canLeave(), domainCapabilities.canLeave()));
  }

  private @Nonnull SpaceUpdateCapabilitiesDto toUpdateCapabilitiesDto(
      @Nonnull UpdateCapabilities<AuthzCapability> authzCapabilities,
      @Nonnull UpdateCapabilities<DomainCapability> domainCapabilities) {
    return new SpaceUpdateCapabilitiesDto(
        cm.toDto(
            authzCapabilities.canChangeCandidatePassword(),
            domainCapabilities.canChangeCandidatePassword()),
        cm.toDto(
            authzCapabilities.canChangeAdvisorPassword(),
            domainCapabilities.canChangeAdvisorPassword()),
        cm.toDto(authzCapabilities.canChangeName(), domainCapabilities.canChangeName()),
        cm.toDto(
            authzCapabilities.canChangeDescription(), domainCapabilities.canChangeDescription()),
        cm.toDto(authzCapabilities.canLock(), domainCapabilities.canLock()),
        cm.toDto(authzCapabilities.canUnlock(), domainCapabilities.canUnlock()),
        cm.toDto(authzCapabilities.canShow(), domainCapabilities.canShow()),
        cm.toDto(authzCapabilities.canHide(), domainCapabilities.canHide()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
