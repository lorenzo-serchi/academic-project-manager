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
      @Nullable LabelDescription description,
      @Nullable LabelColor color,
      @Nullable Label parentLabel) {
    if (labelRepository.existsByNameInSpace(space.getSpaceId(), name)) {
      throw LabelExistsException.ofLabelName(name);
    }
    final Label label =
        LabelFactory.initializeLabel(space, name).description(description).color(color).build();
    if (parentLabel != null) {
      parentLabel.addChild(label);
    }
    return label;
  }
}
