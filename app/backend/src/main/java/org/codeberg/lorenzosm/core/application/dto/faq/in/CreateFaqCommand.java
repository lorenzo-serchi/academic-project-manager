/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.in;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqAnswer;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public class CreateFaqCommand {

  private final SpaceId spaceId;
  private final FaqQuestion question;
  private final FaqAnswer answer;
  private final boolean drafted;
  private final Set<LabelId> labelIds;

  private CreateFaqCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    question = Objects.requireNonNull(builder.question);
    answer = Objects.requireNonNull(builder.answer);
    drafted = builder.drafted;
    labelIds = Set.copyOf(builder.labelIds);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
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

  public @Nonnull Set<LabelId> labelIds() {
    return labelIds;
  }

  public static final class Builder {

    private SpaceId spaceId;
    private FaqQuestion question;
    private FaqAnswer answer;
    private Boolean drafted;
    private Set<LabelId> labelIds = new HashSet<>();

    private Builder() {
    }

    public Builder space(@Nonnull SpaceId spaceId) {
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

    public Builder labelIds(@Nonnull Set<LabelId> labelIds) {
      this.labelIds = labelIds;
      return this;
    }

    public CreateFaqCommand build() {
      return new CreateFaqCommand(this);
    }
  }
}
