/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource.ResourceLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;

public interface ResourceRepository
    extends Repository<Resource, ResourceIdExt, ResourceLoadableField> {

  /**
   * Adds {@code resourceLabelAssignment} and updates the resource's {@code labelsCount}.
   *
   * @throws ResourceException if {@code labelsCount} would exceed {@code labelsLimit}.
   */
  void addResourceLabelAssignment(
      @Nonnull ResourceLabelAssignment resourceLabelAssignment, int labelsLimit);

  /**
   * Removes the {@code ResourceLabelAssignment} identified by {@code resource} and {@code label},
   * and updates the resource's {@code labelsCount}.
   */
  void removeResourceLabelAssignment(@Nonnull Resource resource, @Nonnull Label label);

  void increaseResourceCommentsCount(@Nonnull Resource resource, int commentsLimit);

  void decreaseResourceCommentsCount(@Nonnull Resource resource);
}
