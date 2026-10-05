/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;

public record FileDto(
    @Nonnull String name, @Nonnull byte[] data, int size, @Nonnull String mediaType)
    implements ApplicationDto {

  public FileDto {
    Objects.requireNonNull(name);
    Objects.requireNonNull(data);
    Objects.requireNonNull(mediaType);
  }
}
