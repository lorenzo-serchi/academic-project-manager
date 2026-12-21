/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TopicMessageFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the message.", required = true)
        String messageId,
    @Valid @BeanParam TopicMessageFetchOptionsDto fetchOptions) {

  public static @Nonnull TopicMessageFetchRequest ofDefault(@Nonnull String messageId) {
    return new TopicMessageFetchRequest(messageId, TopicMessageFetchOptionsDto.ofDefault());
  }
}
