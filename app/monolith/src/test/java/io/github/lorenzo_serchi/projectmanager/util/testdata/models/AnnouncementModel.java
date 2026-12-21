/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public final class AnnouncementModel {

  private static final FieldGenerator<AnnouncementTitle> DEFAULT_TITLE =
      ctx ->
          AnnouncementTitle.of(
              ctx.faker()
                  .lorem()
                  .maxLengthSentence(
                      ctx.faker()
                          .random()
                          .nextInt(
                              AnnouncementTitle.MAX_LENGTH / 2, AnnouncementTitle.MAX_LENGTH)));
  private static final FieldGenerator<AnnouncementMessage> DEFAULT_MESSAGE =
      ctx ->
          AnnouncementMessage.of(
              ctx.faker().lorem().maxLengthSentence(AnnouncementMessage.MAX_LENGTH));

  private final FieldGenerator<AnnouncementTitle> title;
  private final FieldGenerator<AnnouncementMessage> message;

  private AnnouncementModel(@Nonnull Builder builder) {
    title = Objects.requireNonNull(builder.title);
    message = Objects.requireNonNull(builder.message);
  }

  public static @Nonnull FieldGenerator<AnnouncementTitle> getDefaultTitle() {
    return DEFAULT_TITLE;
  }

  public static @Nonnull FieldGenerator<AnnouncementMessage> getDefaultMessage() {
    return DEFAULT_MESSAGE;
  }

  public static @Nonnull AnnouncementModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<AnnouncementTitle> title() {
    return title;
  }

  public @Nonnull FieldGenerator<AnnouncementMessage> message() {
    return message;
  }

  public static final class Builder {

    private FieldGenerator<AnnouncementTitle> title = DEFAULT_TITLE;
    private FieldGenerator<AnnouncementMessage> message = DEFAULT_MESSAGE;

    private Builder() {}

    public Builder title(@Nonnull FieldGenerator<AnnouncementTitle> title) {
      this.title = title;
      return this;
    }

    public Builder message(@Nonnull FieldGenerator<AnnouncementMessage> message) {
      this.message = message;
      return this;
    }

    public @Nonnull AnnouncementModel build() {
      return new AnnouncementModel(this);
    }
  }
}
