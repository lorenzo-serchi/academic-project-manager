/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.UpdateTypeDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Inbox", description = "Represents information about a user's inbox.")
@JsonDeserialize(builder = InboxDto.Builder.class)
public class InboxDto implements ApplicationDto {

  // non-optional fields
  public static final String UNSEEN_UPDATES_COUNT = "unseenUpdatesCount";
  // optional fields
  public static final String SUBSCRIPTIONS_KEY = "subscriptions";

  @Schema(description = "Total number of unseen inbox entries.", readOnly = true)
  @JsonProperty(UNSEEN_UPDATES_COUNT)
  private final @NotNull Integer unseenUpdatesCount;

  @Schema(
      description = "The inbox's subscriptions states (optional field).",
      type = SchemaType.ARRAY,
      implementation = InboxSubscriptionDto.class)
  @JsonProperty(SUBSCRIPTIONS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<Set<@Valid InboxSubscriptionDto>> subscriptions;

  private InboxDto(@Nonnull Builder builder) {
    unseenUpdatesCount = builder.unseenUpdatesCount;
    subscriptions = builder.subscriptions != null ? builder.subscriptions.map(Set::copyOf) : null;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull Integer unseenUpdatesCount() {
    return unseenUpdatesCount;
  }

  public @Nonnull NonNullableOptionalField<Set<InboxSubscriptionDto>> subscriptions() {
    return subscriptions;
  }

  @Override
  public int hashCode() {
    return Objects.hash(unseenUpdatesCount, subscriptions);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof InboxDto inboxDto)) return false;
    return Objects.equals(unseenUpdatesCount, inboxDto.unseenUpdatesCount)
        && Objects.equals(subscriptions, inboxDto.subscriptions);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private Integer unseenUpdatesCount;
    private NonNullableOptionalField<Set<InboxSubscriptionDto>> subscriptions;
    private NonNullableOptionalField<Set<UpdateTypeDto>> activeSubscriptions;
    private NonNullableOptionalField<Set<UpdateTypeDto>> disabledSubscriptions;

    private Builder() {}

    @JsonProperty(UNSEEN_UPDATES_COUNT)
    public Builder unseenUpdatesCount(int unseenUpdatesCount) {
      this.unseenUpdatesCount = unseenUpdatesCount;
      return this;
    }

    @JsonProperty(SUBSCRIPTIONS_KEY)
    public Builder subscriptions(@Nonnull Set<InboxSubscriptionDto> subscriptions) {
      this.subscriptions = OptionalField.of(subscriptions);
      return this;
    }

    @JsonIgnore
    public Builder activeSubscriptions(@Nonnull Set<UpdateTypeDto> activeSubscriptions) {
      this.activeSubscriptions = OptionalField.of(activeSubscriptions);
      return this;
    }

    @JsonIgnore
    public Builder disabledSubscriptions(@Nonnull Set<UpdateTypeDto> disabledSubscriptions) {
      this.disabledSubscriptions = OptionalField.of(disabledSubscriptions);
      return this;
    }

    public @Nonnull InboxDto build() {
      if (activeSubscriptions != null || disabledSubscriptions != null) {
        final Set<InboxSubscriptionDto> s = new HashSet<>();
        if (activeSubscriptions != null) {
          s.addAll(
              activeSubscriptions.get().stream()
                  .map(type -> new InboxSubscriptionDto(type, true))
                  .collect(Collectors.toSet()));
        }
        if (disabledSubscriptions != null) {
          s.addAll(
              disabledSubscriptions.get().stream()
                  .map(type -> new InboxSubscriptionDto(type, true))
                  .collect(Collectors.toSet()));
        }
        this.subscriptions = OptionalField.of(s);
      }
      return new InboxDto(this);
    }
  }
}
