/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.label;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public interface LabelRepository extends BaseRepository<Label> {

  Optional<Label> findById(
      @Nonnull LabelId labelId, @Nonnull EntityLoadStrategy<Label> loadStrategy);

  /** Returns all existing labels with ids from the set within the given space. */
  @Nonnull
  Set<Label> findByIdsInSpace(
      @Nonnull Set<LabelId> labelIds,
      @Nonnull SpaceId spaceId,
      @Nonnull EntityLoadStrategy<Label> loadStrategy);

  /** Returns all labels applied to the given task. */
  @Nonnull
  Set<Label> findOfTask(@Nonnull TaskId taskId, @Nonnull EntityLoadStrategy<Label> loadStrategy);

  long labelsCountInSpace (@Nonnull SpaceId spaceId);

  boolean existsByNameInSpace(@Nonnull SpaceId spaceId, @Nonnull LabelName name);
}
