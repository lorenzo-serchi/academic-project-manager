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
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;

@AnalyzeClasses(
    packages = "io.github.lorenzo_serchi",
    importOptions = {ImportOption.DoNotIncludeArchives.class, ImportOption.DoNotIncludeTests.class})
class NamingConventionsTest {

  @ArchTest
  void dtos_have_correct_naming(JavaClasses classes) {
    classes()
        .that()
        .implement(ApplicationDto.class)
        .should()
        .haveSimpleNameEndingWith("Dto")
        .check(classes);
  }
}
