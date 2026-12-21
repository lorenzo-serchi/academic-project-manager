/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public final class TaskModel {

  // parameters
  private static final double DRAFTED_PROBABILITY = 0.1;

  // defaults
  private static final FieldGenerator<TaskTitle> DEFAULT_TITLE =
      ctx -> {
        final String nameString =
            "[" + ctx.faker().number().digits(10) + "] " + ctx.faker().app().name();
        return TaskTitle.of(
            nameString.substring(0, Math.min(nameString.length(), TaskTitle.MAX_LENGTH)));
      };
  private static final FieldGenerator<TaskStatement> DEFAULT_STATEMENT =
      ctx -> TaskStatement.of(ctx.faker().lorem().maxLengthSentence(TaskStatement.MAX_LENGTH));
  private static final FieldGenerator<Boolean> DEFAULT_DRAFTED =
      ctx -> ctx.sampleBernoulli(DRAFTED_PROBABILITY);

  private final FieldGenerator<TaskTitle> title;
  private final FieldGenerator<TaskStatement> statement;
  private final FieldGenerator<Boolean> drafted;

  private TaskModel(@Nonnull Builder builder) {
    title = Objects.requireNonNull(builder.title);
    statement = Objects.requireNonNull(builder.statement);
    drafted = Objects.requireNonNull(builder.drafted);
  }

  public static @Nonnull TaskModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull TaskModel ofNotDrafted() {
    return newBuilder().drafted(false).build();
  }

  public static @Nonnull TaskModel ofDrafted() {
    return newBuilder().drafted(true).build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<TaskTitle> title() {
    return title;
  }

  public @Nonnull FieldGenerator<TaskStatement> statement() {
    return statement;
  }

  public @Nonnull FieldGenerator<Boolean> drafted(@Nonnull SpaceMember creator) {
    return creator.isOrganizer() ? drafted : ctx -> true;
  }

  public @Nonnull FieldGenerator<Boolean> drafted() {
    return drafted;
  }

  public static final class Builder {

    private FieldGenerator<TaskTitle> title = DEFAULT_TITLE;
    private FieldGenerator<TaskStatement> statement = DEFAULT_STATEMENT;
    private FieldGenerator<Boolean> drafted = DEFAULT_DRAFTED;

    private Builder() {}

    public Builder title(@Nonnull FieldGenerator<TaskTitle> title) {
      this.title = title;
      return this;
    }

    public Builder title(@Nonnull TaskTitle title) {
      this.title = ctx -> title;
      return this;
    }

    public Builder statement(@Nonnull FieldGenerator<TaskStatement> statement) {
      this.statement = statement;
      return this;
    }

    public Builder drafted(@Nonnull FieldGenerator<Boolean> drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = ctx -> drafted;
      return this;
    }

    public @Nonnull TaskModel build() {
      return new TaskModel(this);
    }
  }
}
