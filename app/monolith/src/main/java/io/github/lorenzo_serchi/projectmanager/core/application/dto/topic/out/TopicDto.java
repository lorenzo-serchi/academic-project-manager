/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessagesCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicBody;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Topic", description = "A topic in a space.")
@JsonDeserialize(builder = TopicDto.Builder.class)
public class TopicDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String TITLE_KEY = "title";
  public static final String BODY_KEY = "body";
  public static final String URGENCY_KEY = "urgency";
  public static final String LOCKED_KEY = "locked";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String MODIFIED_AT_KEY = "modifiedAt";
  public static final String LAST_ACTIVE_AT_KEY = "lastActiveAt";
  public static final String MESSAGE_COUNT_KEY = "messageCount";
  // optional fields
  public static final String CREATOR_KEY = "creator";
  public static final String LABELS_KEY = "labels";
  public static final String ROOT_MESSAGES_KEY = "rootMessages";

  @Schema(description = "Identifier of the topic.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Title of the topic.")
  @JsonProperty(TITLE_KEY)
  @NotBlank(message = "{topic.dto.title.blank}")
  @Size(max = TopicTitle.MAX_LENGTH, message = "{topic.dto.title.too_long}")
  private final @NotNull String title;

  @Schema(description = "Body of the topic.")
  @JsonProperty(BODY_KEY)
  @NotBlank(message = "{topic.dto.body.blank}")
  @Size(max = TopicBody.MAX_LENGTH, message = "{topic.dto.body.too_long}")
  private final @NotNull String body;

  @Schema(description = "Urgency level of the topic.")
  @JsonProperty(URGENCY_KEY)
  @NotNull(message = "{topic.dto.urgency.required}")
  private final TopicUrgencyDto urgency;

  @Schema(description = "Locked status of the topic.")
  @JsonProperty(LOCKED_KEY)
  @NotNull(message = "{topic.dto.locked.required}")
  private final Boolean locked;

  @Schema(description = "Creation date of the topic.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Last modification date of the topic.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(MODIFIED_AT_KEY)
  private final Instant modifiedAt;

  @Schema(description = "Last active date of the topic.", readOnly = true)
  @JsonProperty(LAST_ACTIVE_AT_KEY)
  private final @NotNull Instant lastActiveAt;

  @Schema(description = "Number of messages in the topic.", required = true, readOnly = true)
  @JsonProperty(MESSAGE_COUNT_KEY)
  private final @NotNull Integer messageCount;

  @Schema(
      description = "Creator of the topic, with user information included (optional field).",
      implementation = SpaceMemberDto.class,
      readOnly = true)
  @JsonProperty(CREATOR_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid SpaceMemberDto> creator;

  @Schema(
      description = "The first page of labels added to the topic (optional field).",
      implementation = LabelsCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(LABELS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid LabelDto>> labels;

  @Schema(
      description = "First page of root messages associated with the topic (optional field).",
      implementation = TopicMessagesCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(ROOT_MESSAGES_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid TopicMessageDto>>
      rootMessages;

  @JsonIgnore private final TopicCapabilities<DomainCapability> domainCapabilities;

  private TopicDto(@Nonnull Builder builder) {
    id = builder.id;
    title = builder.title;
    body = builder.body;
    urgency = builder.urgency;
    locked = builder.locked;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    lastActiveAt = builder.lastActiveAt;
    messageCount = builder.messageCount;
    creator = builder.creator;
    labels = builder.labels;
    rootMessages = builder.rootMessages;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String title() {
    return title;
  }

  public @Nonnull String body() {
    return body;
  }

  public @Nonnull TopicUrgencyDto urgency() {
    return urgency;
  }

  public @Nonnull Boolean locked() {
    return locked;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable Instant modifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Instant lastActiveAt() {
    return lastActiveAt;
  }

  public @Nonnull Integer messageCount() {
    return messageCount;
  }

  public @Nullable NonNullableOptionalField<SpaceMemberDto> creator() {
    return creator;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<LabelDto>> labels() {
    return labels;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<TopicMessageDto>> rootMessages() {
    return rootMessages;
  }

  public @Nullable TopicCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        title,
        body,
        urgency,
        locked,
        createdAt,
        modifiedAt,
        lastActiveAt,
        messageCount,
        creator,
        labels,
        rootMessages,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TopicDto topicDto)) return false;
    return Objects.equals(id, topicDto.id)
        && Objects.equals(title, topicDto.title)
        && Objects.equals(body, topicDto.body)
        && urgency == topicDto.urgency
        && Objects.equals(locked, topicDto.locked)
        && Objects.equals(createdAt, topicDto.createdAt)
        && Objects.equals(modifiedAt, topicDto.modifiedAt)
        && Objects.equals(lastActiveAt, topicDto.lastActiveAt)
        && Objects.equals(messageCount, topicDto.messageCount)
        && Objects.equals(creator, topicDto.creator)
        && Objects.equals(labels, topicDto.labels)
        && Objects.equals(rootMessages, topicDto.rootMessages)
        && Objects.equals(domainCapabilities, topicDto.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String title;
    private String body;
    private TopicUrgencyDto urgency;
    private Boolean locked;
    private Instant createdAt;
    private Instant modifiedAt;
    private Instant lastActiveAt;
    private Integer messageCount;
    private NonNullableOptionalField<SpaceMemberDto> creator;
    private NonNullableOptionalField<CursoredPageDto<LabelDto>> labels;
    private NonNullableOptionalField<CursoredPageDto<TopicMessageDto>> rootMessages;
    private TopicCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(TITLE_KEY)
    public Builder title(@Nonnull String title) {
      this.title = title;
      return this;
    }

    @JsonProperty(BODY_KEY)
    public Builder body(@Nonnull String body) {
      this.body = body;
      return this;
    }

    @JsonProperty(URGENCY_KEY)
    public Builder urgency(@Nonnull TopicUrgencyDto urgency) {
      this.urgency = urgency;
      return this;
    }

    @JsonProperty(LOCKED_KEY)
    public Builder locked(@Nonnull Boolean locked) {
      this.locked = locked;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(MODIFIED_AT_KEY)
    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    @JsonProperty(LAST_ACTIVE_AT_KEY)
    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    @JsonProperty(MESSAGE_COUNT_KEY)
    public Builder messagesCount(@Nonnull Integer messageCount) {
      this.messageCount = messageCount;
      return this;
    }

    @JsonProperty(CREATOR_KEY)
    public Builder creator(@Nonnull SpaceMemberDto creator) {
      this.creator = OptionalField.of(creator);
      return this;
    }

    @JsonProperty(LABELS_KEY)
    public Builder labels(@Nonnull CursoredPageDto<LabelDto> labels) {
      this.labels = OptionalField.of(labels);
      return this;
    }

    @JsonProperty(ROOT_MESSAGES_KEY)
    public Builder rootMessages(@Nonnull CursoredPageDto<TopicMessageDto> rootMessages) {
      this.rootMessages = OptionalField.of(rootMessages);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(@Nonnull TopicCapabilities<DomainCapability> capabilities) {
      this.domainCapabilities = capabilities;
      return this;
    }

    public @Nonnull TopicDto build() {
      return new TopicDto(this);
    }
  }
}
