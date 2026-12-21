/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Objects;
import java.util.Random;
import java.util.regex.Pattern;

@Embeddable
public class LabelColor {

  private static final int SIZE_LIMIT = 9;
  private static final Random RNG = new Random();
  private static final Pattern rgbHexPattern = Pattern.compile("^#[0-9A-F]{6}$");

  @Column(name = "color", length = SIZE_LIMIT)
  @Size(max = SIZE_LIMIT)
  private @NotEmpty String colorRgbHex;

  protected LabelColor() {}

  private LabelColor(@Nonnull String rgbHex) {
    final String normalizedColorHex = rgbHex.toUpperCase();
    if (!rgbHexPattern.matcher(normalizedColorHex).find()) {
      throw LabelException.ofInvalidLabelColorFormat();
    }
    this.colorRgbHex = normalizedColorHex;
  }

  public static @Nonnull LabelColor ofRgb(@Nonnull String rgbHex) {
    return new LabelColor(rgbHex);
  }

  public static @Nonnull LabelColor ofRandom() {
    final String rgbColor =
        String.format(
            "#%02X%02X%02X", RNG.nextInt(0, 256), RNG.nextInt(0, 256), RNG.nextInt(0, 256));
    return new LabelColor(rgbColor);
  }

  public @Nonnull String getRgbHex() {
    return colorRgbHex;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(colorRgbHex);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof LabelColor that)) return false;
    return Objects.equals(colorRgbHex, that.colorRgbHex);
  }

  @Override
  public String toString() {
    return colorRgbHex;
  }
}
