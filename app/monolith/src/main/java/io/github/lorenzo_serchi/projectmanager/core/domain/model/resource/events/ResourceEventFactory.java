/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class ResourceEventFactory extends DomainEventFactory {

  private ResourceEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull ResourceCreated resourceCreated(
      @Nonnull Resource resource, @Nonnull Instant timestamp) {
    return new ResourceCreated(
        randomId(),
        timestamp,
        resource.getResourceId(),
        resource.getParentId(),
        resource.getName(),
        resource.getCreatorUserId());
  }

  /**
   * <strong>Performance note</strong>: {@code resource} is expected to be loaded with its {@code
   * parentFolder}.
   */
  public static @Nonnull ResourceArchived resourceArchived(
      @Nonnull Resource resource,
      @Nullable ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceArchived(
        randomId(),
        timestamp,
        resource.getResourceId(),
        Objects.requireNonNull(resource.getParentId()),
        resource.getName(),
        oldParentId,
        oldName,
        actorUserId);
  }

  /**
   * <strong>Performance note</strong>: {@code resource} is expected to be loaded with its {@code
   * parentFolder}.
   */
  public static @Nonnull ResourceDeleted resourceDeleted(
      @Nonnull Resource resource,
      @Nonnull UserIdExt actorUserId,
      @Nullable ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull Instant timestamp) {
    return new ResourceDeleted(
        randomId(),
        timestamp,
        resource.getResourceId(),
        Objects.requireNonNull(resource.getParentId()),
        resource.getName(),
        oldParentId,
        oldName,
        actorUserId);
  }

  /**
   * <strong>Performance note</strong>: {@code resource} is expected to be loaded with its {@code
   * parentFolder}.
   */
  public static @Nonnull ResourceMoved resourceMoved(
      @Nonnull Resource resource,
      @Nullable ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceMoved(
        randomId(),
        timestamp,
        resource.getResourceId(),
        resource.getParentId(),
        resource.getName(),
        oldParentId,
        oldName,
        actorUserId);
  }

  /**
   * <strong>Performance note</strong>: {@code resource} is expected to be loaded with its {@code
   * parentFolder}.
   */
  public static @Nonnull ResourceRenamed resourceRenamed(
      @Nonnull Resource resource,
      @Nonnull ResourceName oldName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceRenamed(
        randomId(),
        timestamp,
        resource.getResourceId(),
        resource.getParentId(),
        oldName,
        resource.getName(),
        actorUserId);
  }

  /**
   * <strong>Performance note</strong>: {@code resourceLabelAssignment} is expected to be loaded
   * with its {@code resource} and {@code label}.
   */
  public static @Nonnull LabelAssignedToResource labelAssigned(
      @Nonnull ResourceLabelAssignment resourceLabelAssignment, @Nonnull Instant timestamp) {
    return new LabelAssignedToResource(
        randomId(),
        timestamp,
        resourceLabelAssignment.getResource().getResourceId(),
        resourceLabelAssignment.getLabel().getLabelId());
  }

  public static @Nonnull LabelRemovedFromResource labelRemoved(
      @Nonnull Resource resource, @Nonnull Label label, @Nonnull Instant timestamp) {
    return new LabelRemovedFromResource(
        randomId(), timestamp, resource.getResourceId(), label.getLabelId());
  }
}
