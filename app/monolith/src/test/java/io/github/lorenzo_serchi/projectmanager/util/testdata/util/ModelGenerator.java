/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ModelGenerator<M> {

  private final GenerationContext ctx;
  private final M model;

  private ModelGenerator(@Nonnull M model, @Nullable GenerationContext ctx) {
    this.ctx = ctx != null ? ctx : GenerationContext.ofDefault();
    this.model = model;
  }

  public static <M> @Nonnull ModelGenerator<M> fromModel(@Nonnull M model) {
    return new ModelGenerator<>(model, null);
  }

  public <V> @Nonnull V generateField(
      @Nonnull Function<M, FieldGenerator<V>> fieldGeneratorFactory) {
    return fieldGeneratorFactory.apply(model).generate(ctx);
  }

  public <V> @Nullable V generateNullableField(
      @Nonnull Function<M, NullableFieldGenerator<V>> fieldGeneratorFactory) {
    return fieldGeneratorFactory.apply(model).generate(ctx);
  }

  public <V> @Nonnull ModelGenerator<M> generateField(
      @Nonnull Function<M, FieldGenerator<V>> generatorFunction, @Nonnull Consumer<V> consumer) {
    consumer.accept(generatorFunction.apply(model).generate(ctx));
    return this;
  }
}
