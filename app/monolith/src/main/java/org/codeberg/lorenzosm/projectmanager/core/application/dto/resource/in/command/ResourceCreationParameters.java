/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceData;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceName;

public record ResourceCreationParameters(
    @Nullable ResourceIdExt parentFolderId,
    @Nonnull ResourceName name,
    @Nullable ResourceData data) {

  public ResourceCreationParameters {
    Objects.requireNonNull(name);
  }
}
