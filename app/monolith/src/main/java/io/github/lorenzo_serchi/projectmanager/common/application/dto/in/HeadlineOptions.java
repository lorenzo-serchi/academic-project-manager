/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.dto.in;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;

/**
 * Configuration options for headlines returned by text search queries.
 *
 * <p>Headlines are made up of fragments of text deemed relevant to the search query.
 *
 * <p>This is simply what <a
 * href="https://www.postgresql.org/docs/current/textsearch-controls.html#TEXTSEARCH-HEADLINE">PostgreSQL</a>
 * provides.
 *
 * @see QueryRepository#DEFAULT_HEADLINE_MAX_WORDS
 * @see QueryRepository#DEFAULT_HEADLINE_MIN_WORDS
 * @see QueryRepository#DEFAULT_HEADLINE_SHORT_WORD
 * @see QueryRepository#DEFAULT_HEADLINE_HIGHLIGHT_ALL
 * @see QueryRepository#DEFAULT_HEADLINE_MAX_FRAGMENTS
 */
public final class HeadlineOptions {

  private final int maxWords;
  private final int minWords;
  private final int shortWord;
  private final boolean highlightAll;
  private final int maxFragments;

  private HeadlineOptions(@Nonnull Builder builder) {
    maxWords = Validate.that(builder.maxWords, "maxWords").isPositiveOrZero().get();
    minWords = Validate.that(builder.minWords, "minWords").isPositive().get();
    shortWord = Validate.that(builder.shortWord, "shortWord").isPositiveOrZero().get();
    highlightAll = builder.highlightAll;
    maxFragments = Validate.that(builder.maxFragments, "maxFragments").isPositiveOrZero().get();
    Validate.that(minWords, "minWords").isLessThan(maxWords);
  }

  public static @Nonnull HeadlineOptions ofDefault() {
    return new Builder().build();
  }

  public static @Nonnull HeadlineOptions ofMaxWords(int maxWords) {
    return new Builder().maxWords(maxWords).build();
  }

  public static @Nonnull HeadlineOptions ofHighlightAll(boolean highlightAll) {
    return new Builder().highlightAll(highlightAll).build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public int maxWords() {
    return maxWords;
  }

  public int minWords() {
    return minWords;
  }

  public int shortWord() {
    return shortWord;
  }

  public boolean highlightAll() {
    return highlightAll;
  }

  public int maxFragments() {
    return maxFragments;
  }

  public static final class Builder {

    private int maxWords = QueryRepository.DEFAULT_HEADLINE_MAX_WORDS;
    private int minWords = QueryRepository.DEFAULT_HEADLINE_MIN_WORDS;
    private int shortWord = QueryRepository.DEFAULT_HEADLINE_SHORT_WORD;
    private boolean highlightAll = QueryRepository.DEFAULT_HEADLINE_HIGHLIGHT_ALL;
    private int maxFragments = QueryRepository.DEFAULT_HEADLINE_MAX_FRAGMENTS;

    private Builder() {}

    /** Determines the longest headline to output. */
    public Builder maxWords(int maxWords) {
      this.maxWords = maxWords;
      return this;
    }

    /** Determines the shortest headline to output. */
    public Builder minWords(int minWords) {
      this.minWords = minWords;
      return this;
    }

    /**
     * Words of this length or less will be dropped at the start and end of a headline, unless they
     * are query terms.
     */
    public Builder shortWord(int shortWord) {
      this.shortWord = shortWord;
      return this;
    }

    /**
     * If true the whole text will be used as the headline, ignoring {@code maxWords}, {@code
     * minWords}, and {@code shortWord}.
     */
    public Builder highlightAll(boolean highlightAll) {
      this.highlightAll = highlightAll;
      return this;
    }

    /**
     * Maximum number of fragments to display. If set to 0, a non-fragment-based generation method
     * is used.
     */
    public Builder maxFragments(int maxFragments) {
      this.maxFragments = maxFragments;
      return this;
    }

    public @Nonnull HeadlineOptions build() {
      return new HeadlineOptions(this);
    }
  }
}
