/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.RestException;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@ApplicationScoped
public class JsonPatchUtil {

  private final ObjectMapper objectMapper;
  private final DocumentedDtoCache documentedDtoCache;

  @Inject
  public JsonPatchUtil(
      @Nonnull ObjectMapper objectMapper, @Nonnull DocumentedDtoCache documentedDtoCache) {
    this.objectMapper = objectMapper;
    this.documentedDtoCache = documentedDtoCache;
  }

  /**
   * Applies the provided {@code patch}, interpreted as a JSON Merge Patch (RFC 7396), to {@code
   * targetDto} with the following restrictions:
   *
   * <ul>
   *   <li>Both {@code patch} and the {@code JsonNode} obtained from {@code targetDto} must be JSON
   *       objects (according to {@link JsonNode#isObject()}).
   *   <li>Fields documented as read-only in the {@code targetDto} using {@link Schema#readOnly()}
   *       cannot be changed by the {@code patch}.
   *   <li>Fields not visible to Jackson in {@code D} cannot be added by the {@code patch}.
   * </ul>
   *
   * In addition, the resulting DTO is validated against its declared Jakarta Bean Validation
   * constraints.
   *
   * @return a {@code PatchInfo<D>} object to act based on the result of applying the patch.
   * @throws RestException with an appropriate {@code RestError} if any of the aforementioned
   *     restrictions does not hold.
   * @throws ConstraintViolationException if any constraint violation occurs by applying the {@code
   *     patch}.
   * @see PatchInfo#forEachChangedField(BiConsumer)
   */
  public <D> @Nonnull PatchInfo<D> applyMergePatch(
      @Nonnull Class<D> targetDtoType, @Nonnull D targetDto, @Nonnull JsonNode patch) {
    if (!patch.isObject()) {
      throw RestException.ofPatchMustBeAnObject();
    }
    final JsonNode target = objectMapper.valueToTree(targetDto);
    if (!target.isObject()) {
      throw new IllegalArgumentException("Target of the patch must be an object.");
    }
    // ensure no read-only field is changed
    patch
        .fieldNames()
        .forEachRemaining(
            name -> {
              if (documentedDtoCache.isReadOnlyField(targetDtoType, name)) {
                throw RestException.ofImmutableField(name);
              }
            });
    // ensure no non-existent field are added
    patch
        .fieldNames()
        .forEachRemaining(
            name -> {
              if (!documentedDtoCache.isDeclaredField(targetDtoType, name)) {
                throw RestException.ofCannotSetNonExistentField(name);
              }
            });
    // apply the patch ensuring no constraint are violated
    final JsonNode patched;
    final D patchedDto;
    try {
      final JsonMergePatch mergePatch = JsonMergePatch.fromJson(patch);
      patched = mergePatch.apply(target);
      patchedDto = objectMapper.convertValue(patched, targetDtoType);
    } catch (JsonPatchException e) {
      throw new RuntimeException(e);
    }
    try (ValidatorFactory vf = Validation.buildDefaultValidatorFactory()) {
      final Set<ConstraintViolation<D>> violations = vf.getValidator().validate(patchedDto);
      if (!violations.isEmpty()) {
        throw new ConstraintViolationException(violations);
      }
    }

    return new PatchInfo<>(
        patch,
        target,
        patched,
        patchedDto,
        documentedDtoCache.getMutableFieldsNames(targetDtoType));
  }

  public record PatchInfo<D>(
      @Nonnull JsonNode patch,
      @Nonnull JsonNode target,
      @Nonnull JsonNode patched,
      @Nonnull D patchedDto,
      @Nonnull Set<String> mutableFields) {

    // TODO [feature] there needs to be a way to do the same for a nested object (e.g.,
    //  SpacePreferencesDto nested inside a SpaceDto).
    /**
     * Iterates over every mutable field in the type {@code D} that has changed due to the patch,
     * passing its external name (that appears in the serialized JSON) and the patched DTO of type
     * {@code D} to the {@code mutableFieldConsumer}.
     */
    public void forEachChangedField(@Nonnull BiConsumer<String, D> mutableFieldConsumer) {
      patch
          .fieldNames()
          .forEachRemaining(
              patchFieldName -> {
                if (mutableFields.contains(patchFieldName)
                    && !Objects.equals(target.get(patchFieldName), patched.get(patchFieldName))) {
                  mutableFieldConsumer.accept(patchFieldName, patchedDto);
                }
              });
    }
  }
}
