/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;

@AnalyzeClasses(
    packages = "org.codeberg.lorenzosm",
    importOptions = {ImportOption.DoNotIncludeArchives.class, ImportOption.DoNotIncludeTests.class})
class PackageConventionsTest {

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
