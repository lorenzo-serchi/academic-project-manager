/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.serde.openapi;

import io.quarkus.smallrye.openapi.OpenApiFilter;
import io.quarkus.smallrye.openapi.OpenApiFilter.RunStage;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.OASFilter;
import org.eclipse.microprofile.openapi.models.OpenAPI;

// Quarkus specific annotation. Avoids manual configuration (mp.openapi.filter)
@ApplicationScoped
@OpenApiFilter(stages = {RunStage.RUNTIME_STARTUP})
public class MaxFormAttributeSizeOasFilter implements OASFilter {

  @Inject
  @ConfigProperty(name = "quarkus.http.limits.max-form-attribute-size")
  private String maxSize;

  @Override
  public void filterOpenAPI(OpenAPI openAPI) {
    openAPI.addExtension("x-max-form-attribute-size", parseSizeToBytes(maxSize));
  }

  private long parseSizeToBytes(String s) {
    if (s == null || s.isEmpty()) {
      throw new NumberFormatException("Empty or null string cannot be parsed as a memory size");
    }
    final char lastChar = s.charAt(s.length() - 1);
    if (Character.isDigit(lastChar)) {
      return Long.parseLong(s);
    }
    final String numericPart = s.substring(0, s.length() - 1);
    final int shiftAmount =
        switch (Character.toUpperCase(lastChar)) {
          case 'K' -> 10;
          case 'M' -> 20;
          case 'G' -> 30;
          default -> throw new NumberFormatException("Unsupported memory size suffix.");
        };
    return Long.parseLong(numericPart) << shiftAmount;
  }
}
