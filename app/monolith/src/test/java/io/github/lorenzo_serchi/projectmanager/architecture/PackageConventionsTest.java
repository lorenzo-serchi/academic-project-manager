/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import org.junit.jupiter.api.Disabled;

@AnalyzeClasses(
    packages = "io.github.lorenzo_serchi",
    importOptions = {ImportOption.DoNotIncludeArchives.class, ImportOption.DoNotIncludeTests.class})
class PackageConventionsTest {

  @Disabled("Not aligned with code")
  @ArchTest
  void commands_are_in_the_correct_package(JavaClasses classes) {
    classes()
        .that()
        .haveSimpleNameEndingWith("Command")
        .and()
        .resideInAnyPackage("..core.application.dto..")
        .should()
        .resideInAnyPackage("..core.application.dto.*.in..")
        .check(classes);

    classes()
        .that()
        .haveSimpleNameEndingWith("Command")
        .and()
        .resideOutsideOfPackage("..core.application.dto..")
        .should()
        .resideInAnyPackage("..dto..in..")
        .allowEmptyShould(true)
        .check(classes);
  }

  @Disabled("Not aligned with code")
  @ArchTest
  void queries_are_in_the_correct_package(JavaClasses classes) {
    classes()
        .that()
        .haveSimpleNameEndingWith("Query")
        .and()
        .resideInAnyPackage("..core.application.dto..")
        .should()
        .resideInAnyPackage("..dto.*.in..")
        .check(classes);

    classes()
        .that()
        .haveSimpleNameEndingWith("Query")
        .and()
        .resideOutsideOfPackage("..core.application.dto..")
        .should()
        .resideInAnyPackage("..dto..in..")
        .check(classes);
  }
}
