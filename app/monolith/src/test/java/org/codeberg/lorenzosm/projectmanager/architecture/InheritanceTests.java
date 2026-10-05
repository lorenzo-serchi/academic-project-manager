/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.codeberg.lorenzosm.projectmanager.architecture.HexagonalTest.areEntityDtos;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;

@AnalyzeClasses(
    packages = "org.codeberg.lorenzosm",
    importOptions = {ImportOption.DoNotIncludeArchives.class, ImportOption.DoNotIncludeTests.class})
class InheritanceTests {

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
