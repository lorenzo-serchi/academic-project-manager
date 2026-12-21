/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaPackage;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.library.metrics.ArchitectureMetrics;
import com.tngtech.archunit.library.metrics.ComponentDependencyMetrics;
import com.tngtech.archunit.library.metrics.LakosMetrics;
import com.tngtech.archunit.library.metrics.MetricsComponents;
import com.tngtech.archunit.library.metrics.VisibilityMetrics;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Disabled;

// see: https://www.archunit.org/userguide/html/000_Index.html#_software_architecture_metrics
@AnalyzeClasses(
    packages = "io.github.lorenzo_serchi",
    importOptions = {ImportOption.DoNotIncludeArchives.class, ImportOption.DoNotIncludeTests.class})
class ArchitectureMetricsTest {

  @ArchTest
  void john_lakos_cumulative_dependency_metrics(JavaClasses classes) {
    MetricsComponents<JavaClass> components = MetricsComponents.fromClasses(classes);

    LakosMetrics metrics = ArchitectureMetrics.lakosMetrics(components);

    System.out.println("\n=== CUMULATIVE DEPENDENCY METRICS ===");
    System.out.printf(
        "Cumulative Component Dependency (CCD): %d%n", metrics.getCumulativeComponentDependency());
    System.out.printf(
        "Average Component Dependency (ACD): %.2f%n", metrics.getAverageComponentDependency());
    System.out.printf(
        "Relative Average Component Dependency (RACD):  %.2f%n",
        metrics.getRelativeAverageComponentDependency());
    System.out.printf(
        "Normalized Cumulative Component Dependency (NCCD):  %.2f%n",
        metrics.getNormalizedCumulativeComponentDependency());
  }

  @ArchTest
  void robert_c_martin_component_dependency_metrics(JavaClasses classes) {
    List<JavaPackage> packages = getComponentPackages(classes);

    MetricsComponents<JavaClass> components = MetricsComponents.fromPackages(packages);

    ComponentDependencyMetrics metrics = ArchitectureMetrics.componentDependencyMetrics(components);

    System.out.println("\n=== COMPONENT DEPENDENCY METRICS ===");
    System.out.println(
        "Efferent Coupling (Ce), Afferent Coupling (Ca), Instability (O), Abstractness (A), Distance from Main Sequence (D)");
    for (JavaPackage javaPackage : packages) {
      String componentIdentifier = javaPackage.getName();
      System.out.printf(
          "(Ce: %d) (Ca: %d) (I: %.2f) (A: %.2f) (D: %.2f) for %s%n",
          metrics.getEfferentCoupling(componentIdentifier),
          metrics.getAfferentCoupling(componentIdentifier),
          metrics.getInstability(componentIdentifier),
          metrics.getAbstractness(componentIdentifier),
          metrics.getNormalizedDistanceFromMainSequence(componentIdentifier),
          componentIdentifier);
    }
  }

  @ArchTest
  void herbert_dowalil_visibility_metrics(JavaClasses classes) {
    List<JavaPackage> packages = getComponentPackages(classes);

    MetricsComponents<JavaClass> components = MetricsComponents.fromPackages(packages);

    VisibilityMetrics metrics = ArchitectureMetrics.visibilityMetrics(components);

    System.out.println("\n=== VISIBILITY METRICS ===");
    System.out.println(
        "Average Relative Visibility (ARV): " + metrics.getAverageRelativeVisibility());
    System.out.println(
        "Global Relative Visibility (GRV): " + metrics.getGlobalRelativeVisibility());
    System.out.println("Relative Visibilities (RV):");
    for (JavaPackage javaPackage : packages) {
      String componentIdentifier = javaPackage.getName();
      System.out.printf(
          "%.2f for %s%n", metrics.getRelativeVisibility(componentIdentifier), componentIdentifier);
    }
  }

  private List<JavaPackage> getComponentPackages(JavaClasses classes) {
    return Stream.of(
            classes
                .getPackage("io.github.lorenzo_serchi.projectmanager.core.adapters")
                .getSubpackages(),
            classes
                .getPackage("io.github.lorenzo_serchi.projectmanager.core.application")
                .getSubpackages(),
            classes
                .getPackage("io.github.lorenzo_serchi.projectmanager.core.domain")
                .getSubpackages(),
            classes
                .getPackage("io.github.lorenzo_serchi.projectmanager.common.adapters")
                .getSubpackages(),
            classes
                .getPackage("io.github.lorenzo_serchi.projectmanager.common.application")
                .getSubpackages(),
            classes
                .getPackage("io.github.lorenzo_serchi.projectmanager.common.domain")
                .getSubpackages())
        .flatMap(Set::stream)
        .sorted(Comparator.comparing(JavaPackage::getName))
        .toList();
  }
}
