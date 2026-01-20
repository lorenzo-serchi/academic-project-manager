/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceException;

@Embeddable
public class ResourceName {

  public static final int MAX_TEXT_LENGTH = 255;
  private static final Pattern FORBIDDEN_PATTERN = Pattern.compile("[/\"'\\\\]");

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "name", length = MAX_TEXT_LENGTH)
  private @NotBlank String nameText;

  protected ResourceName() {}

  public ResourceName(@Nonnull String nameText) {
    this.nameText = Objects.requireNonNull(nameText);
    final Matcher matcher = FORBIDDEN_PATTERN.matcher(this.nameText);
    if (matcher.find()) {
      throw ResourceException.ofInvalidResourceName(this.nameText, matcher.group());
    }
  }

  public static @Nonnull ResourceName of(@Nonnull String nameText) {
    return new ResourceName(nameText);
  }

  public @Nonnull String getText() {
    return nameText;
  }
}
