/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;

@AnalyzeClasses(
    packages = "org.codeberg.lorenzosm",
    importOptions = {ImportOption.DoNotIncludeArchives.class, ImportOption.DoNotIncludeTests.class})
class HexagonalTest {

  public static final DescribedPredicate<JavaClass> areEntityDtos =
      new DescribedPredicate<>(" are entity DTOs") {
        @Override
        public boolean test(JavaClass javaClass) {
          return simpleNameEndingWith("EntityDto").test(javaClass);
        }
      };
  private static final DescribedPredicate<JavaClass> areCommonDependencies =
      new DescribedPredicate<>(" are dependencies shared across the whole application") {
        @Override
        public boolean test(JavaClass javaClass) {
          return resideInAnyPackage(
                  "..common.util..", "jakarta.annotation..", "org.slf4j..", "java..")
              .test(javaClass);
        }
      };

  @ArchTest
  void controllers_only_depend_on_application_services(JavaClasses classes) {
    classes()
        .that()
        .haveSimpleNameEndingWith("Resource")
        .and()
        .resideInAnyPackage("..adapters.rest..")
        .should()
        .onlyDependOnClassesThat(
            resideInAnyPackage(
                    "..rest..",
                    "..application.dto..",
                    "..application.services..",
                    "io.quarkiverse.bucket4j..", // FIXME: remove (framework specific)
                    "com.github.fge.jsonpatch..",
                    "org.eclipse.microprofile.openapi..",
                    "jakarta.ws.rs..",
                    "jakarta.validation..",
                    "jakarta.inject..")
                .or(assignableTo(EntityNotFoundException.class))
                .or(areCommonDependencies))
        .check(classes);
  }

  @ArchTest
  void application_only_depends_on_domain(JavaClasses classes) {
    classes()
        .that()
        .resideInAPackage("..application..")
        .should()
        .onlyDependOnClassesThat(
            resideInAnyPackage(
                    "..application..",
                    "..domain..",
                    "org.eclipse.microprofile.openapi..", // FIXME: remove (rest adapter)
                    "com.fasterxml.jackson..", // FIXME: remove (rest adapter)
                    "io.quarkus.arc..", // FIXME: [portability] remove
                    "jakarta.transaction..",
                    "jakarta.enterprise.context..",
                    "jakarta.interceptor..",
                    "jakarta.inject..",
                    "jakarta.enterprise.inject..",
                    "jakarta.validation.constraints..")
                .or(areCommonDependencies))
        .check(classes);
  }

  @ArchTest
  void domain_does_not_depend_on_outside_layers(JavaClasses classes) {
    classes()
        .that()
        .resideInAPackage("..domain..")
        .should()
        .onlyDependOnClassesThat(
            resideInAnyPackage(
                    "..domain..",
                    "..domain.model..",
                    "..shared.util..",
                    "jakarta.validation..",
                    "jakarta.persistence..",
                    "jakarta.enterprise.context..",
                    "org.hibernate.annotations..", // FIXME: [portability] remove
                    "io.hypersistence.utils..",
                    "jakarta.inject..")
                .or(areCommonDependencies))
        .check(classes);
  }

  @ArchTest
  void domain_model_does_not_depend_on_services_or_outside_layers(JavaClasses classes) {
    classes()
        .that()
        .resideInAPackage("..domain.model..")
        .should()
        .onlyDependOnClassesThat(
            resideInAnyPackage(
                    "..domain.model..",
                    "org.hibernate.annotations..", // FIXME: [portability] remove
                    "io.hypersistence.utils..",
                    "jakarta.validation..",
                    "jakarta.persistence..")
                .or(areCommonDependencies))
        .check(classes);
  }

  @ArchTest
  void adapters_do_not_depend_on_each_other(JavaClasses classes) {
    slices().matching("..adapters.(*)").should().notDependOnEachOther().check(classes);
  }

  @ArchTest
  void application_mappers_only_depend_on_domain_model_or_application_dtos(JavaClasses classes) {
    classes()
        .that()
        .resideInAnyPackage("..application.mappers..")
        .should()
        .onlyDependOnClassesThat(
            resideInAnyPackage(
                    "..application.mappers..",
                    "..application.exceptions..",
                    "..domain.model..",
                    "..application.dto..",
                    "jakarta.enterprise.inject..",
                    "com.fasterxml.jackson..",
                    "jakarta.enterprise.context..",
                    "jakarta.inject..")
                .or(areEntityDtos)
                .or(areCommonDependencies))
        .check(classes);
  }

  @ArchTest
  void commands_and_queries_only_depend_on_domain_model(JavaClasses classes) {
    final DescribedPredicate<JavaClass> areCommandsAndQueries =
        describe(
            "are Commands and Queries",
            simpleNameEndingWith("Command").or(simpleNameEndingWith("Query")));
    final DescribedPredicate<JavaClass> areInnerClasses =
        describe("are inner classes", belongTo(areCommandsAndQueries));

    classes()
        .that(areCommandsAndQueries)
        .should()
        .onlyDependOnClassesThat(
            resideInAnyPackage("..domain.model..", "..application.dto..")
                .or(areInnerClasses)
                .or(areCommonDependencies))
        .check(classes);
  }
}
