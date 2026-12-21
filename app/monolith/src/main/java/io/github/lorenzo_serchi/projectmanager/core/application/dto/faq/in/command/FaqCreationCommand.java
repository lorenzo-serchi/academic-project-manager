/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public class FaqCreationCommand {

  private final SpaceIdExt spaceId;
  private final FaqQuestion question;
  private final FaqAnswer answer;
  private final boolean drafted;
  private final Set<LabelIdExt> labelIds;

  private FaqCreationCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    question = Objects.requireNonNull(builder.question);
    answer = Objects.requireNonNull(builder.answer);
    drafted = builder.drafted;
    labelIds = Set.copyOf(builder.labelIds);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull FaqQuestion question() {
    return question;
  }

  public @Nonnull FaqAnswer answer() {
    return answer;
  }

  public boolean drafted() {
    return drafted;
  }

  public @Nonnull Set<LabelIdExt> labelIds() {
    return labelIds;
  }

  public static final class Builder {

    private SpaceIdExt spaceId;
    private FaqQuestion question;
    private FaqAnswer answer;
    private Boolean drafted;
    private Set<LabelIdExt> labelIds = new HashSet<>();

    private Builder() {}

    public Builder space(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder question(@Nonnull FaqQuestion question) {
      this.question = question;
      return this;
    }

    public Builder answer(@Nonnull FaqAnswer answer) {
      this.answer = answer;
      return this;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder labelIds(@Nonnull Set<LabelIdExt> labelIds) {
      this.labelIds = labelIds;
      return this;
    }

    public FaqCreationCommand build() {
      return new FaqCreationCommand(this);
    }
  }
}
