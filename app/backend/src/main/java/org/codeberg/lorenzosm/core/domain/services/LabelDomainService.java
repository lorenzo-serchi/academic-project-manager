/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelColor;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.core.domain.model.label.LabelFactory;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelExistsException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

@Dependent
public class LabelDomainService {

  private final LabelRepository labelRepository;

  @Inject
  LabelDomainService(@Nonnull LabelRepository labelRepository) {
    this.labelRepository = labelRepository;
  }

  public @Nonnull Label createLabel(
      @Nonnull Space space,
      @Nonnull LabelName name,
      @Nonnull LabelDescription description,
      @Nullable LabelColor color,
      @Nullable Label parentLabel) {
    if (labelRepository.existsByNameInSpace(space.getSpaceId(), name)) {
      throw LabelExistsException.ofLabelName(name);
    }
    // FIXME: [concurrency] the "max labels" invariant may be violated. One way would be to store it
    // on the Space aggregate (but that would violate the 'update one aggregate per transaction' rule)
    if (labelRepository.labelsCountInSpace(space.getSpaceId()) >= Space.MAX_LABELS) {
      throw LabelException.ofTooManyLabelsInSpace(Space.MAX_LABELS);
    }
    final Label label =
        LabelFactory.initializeLabel(space, name, description).color(color).build();
    if (parentLabel != null) {
      parentLabel.addChild(label);
    }
    return label;
  }
}
