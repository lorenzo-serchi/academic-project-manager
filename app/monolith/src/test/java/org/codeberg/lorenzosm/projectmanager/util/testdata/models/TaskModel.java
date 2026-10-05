/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.function.Function;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.FieldGenerator;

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
  private static final Function<SpaceMember, FieldGenerator<Boolean>> DEFAULT_DRAFTED =
      creator ->
          creator.isOrganizer() ? ctx -> ctx.sampleBernoulli(DRAFTED_PROBABILITY) : ctx -> true;

  private final FieldGenerator<TaskTitle> title;
  private final FieldGenerator<TaskStatement> statement;
  private final Function<SpaceMember, FieldGenerator<Boolean>> drafted;

  private TaskModel(@Nonnull Builder builder) {
    title = Objects.requireNonNull(builder.title);
    statement = Objects.requireNonNull(builder.statement);
    drafted = Objects.requireNonNull(builder.drafted);
  }

  public static @Nonnull TaskModel ofDefault() {
    return newBuilder().build();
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
    return drafted.apply(creator);
  }

  public static final class Builder {

    private FieldGenerator<TaskTitle> title = DEFAULT_TITLE;
    private FieldGenerator<TaskStatement> statement = DEFAULT_STATEMENT;
    private Function<SpaceMember, FieldGenerator<Boolean>> drafted = DEFAULT_DRAFTED;

    private Builder() {}

    public Builder title(@Nonnull FieldGenerator<TaskTitle> title) {
      this.title = title;
      return this;
    }

    public Builder statement(@Nonnull FieldGenerator<TaskStatement> statement) {
      this.statement = statement;
      return this;
    }

    public Builder drafted(@Nonnull Function<SpaceMember, FieldGenerator<Boolean>> drafted) {
      this.drafted = drafted;
      return this;
    }

    public @Nonnull TaskModel build() {
      return new TaskModel(this);
    }
  }
}
