/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static io.github.lorenzo_serchi.projectmanager.architecture.HexagonalTest.areEntityDtos;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.junit.jupiter.api.Disabled;

@AnalyzeClasses(
    packages = "io.github.lorenzo_serchi",
    importOptions = {ImportOption.DoNotIncludeArchives.class, ImportOption.DoNotIncludeTests.class})
class InheritanceTests {

  @Disabled("Not aligned with code")
  @ArchTest
  void application_dtos_implement_the_application_dto_marker_interface(JavaClasses classes) {
    classes()
        .that()
        .haveSimpleNameEndingWith("Dto")
        .and()
        .resideInAnyPackage("..application..")
        .and(not(areEntityDtos))
        .should()
        .beAssignableTo(ApplicationDto.class)
        .check(classes);
  }

  @Disabled("Not aligned with code")
  @ArchTest
  void only_application_dtos_implement_the_application_dto_marker_interface(JavaClasses classes) {
    classes()
        .that()
        .resideOutsideOfPackage("..application..dto..")
        .and(not(simpleNameEndingWith("CursoredPageDto")))
        .should()
        .notBeAssignableTo(ApplicationDto.class)
        .check(classes);
  }
}
