/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "Capability",
    description = "Represents a capability to perform a certain action on a resource.")
public record CapabilityDto(
    @Schema(description = "Whether the capability is granted or not.", required = true)
        boolean value,
    @Schema(
            description =
                "Reasons as to why the capability was denied. There is no guarantee that it will be"
                    + " included in the response.")
        @JsonInclude(Include.NON_NULL)
        @Nullable
        // FIXME [portability] this uses a Quarkus specific extension.
        //  (see: https://quarkus.io/extensions/io.quarkiverse.httpproblem/quarkus-http-problem/)
        Set<HttpProblem> denialReasons) {

  public static @Nonnull CapabilityDto and(
      @Nonnull CapabilityDto first, @Nonnull CapabilityDto second, boolean useFirstReason) {
    return new CapabilityDto(
        first.value && second.value, useFirstReason ? first.denialReasons : second.denialReasons);
  }
}
