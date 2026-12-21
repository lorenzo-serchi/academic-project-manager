/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;

@ApplicationScoped
public class LabelMapper {

  private final PageMapper pageMapper;

  @Inject
  public LabelMapper(@Nonnull PageMapper pageMapper) {
    this.pageMapper = pageMapper;
  }

  public @Nonnull LabelDto toSummaryAppDto(@Nonnull Label label) {
    return toAppDtoBuilder(label).build();
  }

  /**
   * Create a {@code LabelDto} with fields set based on {@code fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the label is expected to be loaded with:
   *
   * <ul>
   *   <li>its {@code space} if {@link LabelFetchOptionalField#SPACE_ID SPACE_ID} is in {@code
   *       fieldsToInclude}.
   *   <li>its {@code parent} if {@link LabelFetchOptionalField#PARENT_ID PARENT_ID} is in {@code
   *       fieldsToInclude}.
   *
   * @throws NullPointerException if:
   *     <ul>
   *       <li>{@code ancestors} is {@code null} and {@link LabelFetchOptionalField#ANCESTORS
   *           ANCESTORS} or {@link LabelFetchOptionalField#ANCESTOR_CHILDREN} is in {@code
   *           fieldsToInclude}
   *       <li>{@code childrenMap} is {@code null} and {@link LabelFetchOptionalField#CHILDREN
   *           CHILDREN} or {@link LabelFetchOptionalField#ANCESTOR_CHILDREN ANCESTOR_CHILDREN} is
   *           in {@code fieldsToInclude}
   *       <li>{@code domainCapabilities} is {@code null} and {@link
   *           LabelFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   *     </ul>
   */
  public @Nonnull LabelDto toAppDto(
      @Nonnull Label label,
      @Nullable CursoredPage<LabelEntityDto> ancestors,
      @Nullable Map<Long, CursoredPage<LabelEntityDto>> childrenMap,
      @Nullable LabelCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<LabelFetchOptionalField> fieldsToInclude) {
    return doToAppDto(label, ancestors, childrenMap, domainCapabilities, fieldsToInclude);
  }

  public @Nonnull CursoredPageDto<LabelDto> toSummaryAppPageDto(
      @Nonnull CursoredPage<LabelEntityDto> entityDtos) {
    return doToAppPageDto(entityDtos);
  }

  public @Nonnull CursoredPageDto<LabelDto> toAppPageDto(
      @Nonnull CursoredPage<LabelEntityDto> entityDtos,
      @Nonnull Set<LabelListOptionalField> fieldsToInclude) {
    return doToAppPageDto(entityDtos, fieldsToInclude);
  }

  public @Nonnull LabelDto toSummaryAppDto(@Nonnull LabelEntityDto entityDto) {
    return doToAppSummaryDto(entityDto);
  }

  public @Nonnull LabelDto toAppDto(
      @Nonnull LabelEntityDto entityDto, @Nonnull Set<LabelListOptionalField> fieldsToInclude) {
    return doToAppDto(entityDto, fieldsToInclude);
  }

  private @Nonnull LabelDto doToAppDto(
      @Nonnull Label label,
      @Nullable CursoredPage<LabelEntityDto> ancestors,
      @Nullable Map<Long, CursoredPage<LabelEntityDto>> childrenMap,
      @Nullable LabelCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<LabelFetchOptionalField> fieldsToInclude) {
    final var labelDto = toAppDtoBuilder(label);
    for (LabelFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case SPACE_ID -> labelDto.spaceId(label.getSpace().getSpaceId().toString());
            case PARENT_ID ->
                labelDto.parentLabelId(
                    label.getParent() != null ? label.getParent().getLabelId().toString() : null);
            case ANCESTORS, ANCESTOR_CHILDREN -> {
              final Set<LabelListOptionalField> ancestorFieldsToInclude = new HashSet<>();
              if (fieldToInclude == LabelFetchOptionalField.ANCESTOR_CHILDREN) {
                Objects.requireNonNull(ancestors).stream()
                    .forEach(a -> Objects.requireNonNull(childrenMap).get(a.id()));
                ancestorFieldsToInclude.add(LabelListOptionalField.CHILDREN);
              }
              yield labelDto.ancestors(
                  doToAppPageDto(Objects.requireNonNull(ancestors), ancestorFieldsToInclude));
            }
            case CHILDREN ->
                labelDto.children(
                    toSummaryAppPageDto(
                        Objects.requireNonNull(childrenMap).get(label.getIdNonNull())));
            case CAPABILITIES ->
                labelDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return labelDto.build();
  }

  private @Nonnull LabelDto doToAppSummaryDto(@Nonnull LabelEntityDto entityDto) {
    return doToAppDto(entityDto, emptySet());
  }

  private @Nonnull LabelDto doToAppDto(
      @Nonnull LabelEntityDto entityDto, @Nonnull Set<LabelListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var labelDto =
        LabelDto.newBuilder()
            .id(entityDto.labelId().toString())
            .name(entityDto.name().getText())
            .description(entityDto.description().getText())
            .createdAt(entityDto.createdAt())
            .modifiedAt(entityDto.modifiedAt())
            .color(entityDto.color().getRgbHex())
            .childrenCount(entityDto.childrenCount());
    for (LabelListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case SPACE_ID ->
                labelDto.spaceId(Objects.requireNonNull(entityDto.spaceId()).toString());
            case PARENT_ID ->
                labelDto.parentLabelId(
                    Objects.requireNonNull(entityDto.parentLabelId()).toString());
            case CHILDREN ->
                labelDto.children(doToAppPageDto(Objects.requireNonNull(entityDto.children())));
            case ANCESTORS, ANCESTOR_CHILDREN ->
                labelDto.ancestors(doToAppPageDto(Objects.requireNonNull(entityDto.ancestors())));
          };
    }
    return labelDto.build();
  }

  private @Nonnull CursoredPageDto<LabelDto> doToAppPageDto(
      @Nonnull CursoredPage<LabelEntityDto> entityDtos) {
    return doToAppPageDto(entityDtos, emptySet());
  }

  private @Nonnull CursoredPageDto<LabelDto> doToAppPageDto(
      @Nonnull CursoredPage<LabelEntityDto> entityDtos,
      @Nonnull Set<LabelListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> toAppDto(entityDto, fieldsToInclude));
  }

  /** Map the provided {@code label} to a {@code LabelDto.Builder} with non-optional fields set. */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull Label label) {
    return LabelDto.newBuilder()
        .id(label.getLabelId().toString())
        .name(label.getName().getText())
        .description(label.getDescription().getText())
        .createdAt(label.getCreatedAt())
        .modifiedAt(label.getModifiedAt())
        .color(label.getColor().getRgbHex())
        .childrenCount(label.getChildrenCount());
  }
}
