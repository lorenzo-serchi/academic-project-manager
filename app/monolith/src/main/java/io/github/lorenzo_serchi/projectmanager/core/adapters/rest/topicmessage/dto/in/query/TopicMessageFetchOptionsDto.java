/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.QueryParam;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TopicMessageFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the topic message. By default, none are included.")
        Set<TopicMessageFetchOptionalFieldDto> fieldsToInclude) {

  public static @Nonnull TopicMessageFetchOptionsDto ofDefault() {
    return new TopicMessageFetchOptionsDto(emptySet());
  }
}
