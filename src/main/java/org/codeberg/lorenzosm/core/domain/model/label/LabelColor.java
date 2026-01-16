/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.label;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Random;
import java.util.regex.Pattern;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException;

@Embeddable
public class LabelColor {

  private static final int SIZE_LIMIT = 9;
  private static final Random RNG = new Random();
  private static final Pattern argbHexPattern = Pattern.compile("^#[0-9A-F]{8}$");

  @Column(name = "color", length = SIZE_LIMIT)
  @Size(max = SIZE_LIMIT)
  private @NotEmpty String colorArgbHex;

  protected LabelColor() {}

  private LabelColor(@Nonnull String argbHex) {
    final String normalizedColorHex = argbHex.toUpperCase();
    if (!argbHexPattern.matcher(normalizedColorHex).find()) {
      throw LabelException.ofInvalidLabelColorFormat();
    }
    this.colorArgbHex = normalizedColorHex;
  }

  public static @Nonnull LabelColor ofArgb(@Nonnull String argbHex) {
    return new LabelColor(argbHex);
  }

  public static @Nonnull LabelColor ofRandom() {
    final String argbColor =
        String.format(
            "#%02X%02X%02X%02X",
            RNG.nextInt(0, 256), RNG.nextInt(0, 256), RNG.nextInt(0, 256), RNG.nextInt(0, 256));
    return new LabelColor(argbColor);
  }

  public @Nonnull String getArgbHex() {
    return colorArgbHex;
  }
}
