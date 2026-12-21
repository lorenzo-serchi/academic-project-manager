/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util;

import static java.util.Collections.emptySet;
import static java.util.stream.Collectors.toMap;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import io.quarkus.runtime.Startup;
import jakarta.annotation.Nonnull;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// FIXME [portability] this uses a Quarkus specific annotation (@Startup)
//  (see: https://quarkus.io/guides/cdi-reference#startup_event)
@Startup
@ApplicationScoped
public class DocumentedDtoCache {

  private static final Map<Class<?>, Map<String, FieldDetails>> BY_TYPE = new HashMap<>();
  private static final Map<Class<?>, Set<String>> MUTABLE_BY_TYPE = new HashMap<>();
  private static final boolean DEFAULT_READ_ONLY;
  private static final String COMMON_APPLICATION_DTO_PACKAGE =
      "io.github.lorenzo_serchi.projectmanager.common.application.dto";
  private static final String COMMON_REST_DTO_PACKAGE =
      "io.github.lorenzo_serchi.projectmanager.common.rest.dto";
  private static final String CORE_APPLICATION_DTO_PACKAGE =
      "io.github.lorenzo_serchi.projectmanager.core.application.dto";
  private static final String CORE_REST_ADAPTER_PACKAGE =
      "io.github.lorenzo_serchi.projectmanager.core.rest";
  private static final Logger log = LoggerFactory.getLogger(DocumentedDtoCache.class);

  static {
    // get the default read-only behavior from the
    // org.eclipse.microprofile.openapi.annotations.media.Schema annotation
    try {
      final Method readOnlyMethod = Schema.class.getMethod("readOnly");
      final Object declaredDefaultObj = readOnlyMethod.getDefaultValue();
      if (!(declaredDefaultObj instanceof Boolean declaredDefaultReadOnly)) {
        throw new RuntimeException(
            "Unexpected type for the default value of the annotation member 'readOnly'. Expected boolean, got "
                + (declaredDefaultObj != null ? declaredDefaultObj.getClass() : null));
      }
      DEFAULT_READ_ONLY = declaredDefaultReadOnly;
    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    }
  }

  private final ObjectMapper objectMapper;

  @Inject
  public DocumentedDtoCache(@Nonnull ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public <D> boolean isReadOnlyField(@Nonnull Class<D> beanClass, @Nonnull String externalName) {
    final Map<String, FieldDetails> classPropertyMap = BY_TYPE.get(beanClass);
    return classPropertyMap.get(externalName).readOnly;
  }

  public boolean isDeclaredField(@Nonnull Class<?> beanClass, @Nonnull String externalName) {
    final Map<String, FieldDetails> classPropertyMap = BY_TYPE.get(beanClass);
    return classPropertyMap != null && classPropertyMap.get(externalName) != null;
  }

  public @Nonnull Set<String> getMutableFieldsNames(@Nonnull Class<?> beanClass) {
    return MUTABLE_BY_TYPE.get(beanClass) != null ? MUTABLE_BY_TYPE.get(beanClass) : emptySet();
  }

  @PostConstruct
  public void buildCache() {
    final List<Class<?>> documentedDtoClasses;
    try (ScanResult scanResult =
        new ClassGraph()
            .acceptPackages(
                COMMON_APPLICATION_DTO_PACKAGE,
                COMMON_REST_DTO_PACKAGE,
                CORE_APPLICATION_DTO_PACKAGE,
                CORE_REST_ADAPTER_PACKAGE)
            .enableClassInfo()
            .enableAnnotationInfo()
            .scan()) {
      documentedDtoClasses =
          scanResult
              .getClassesWithAnnotation(Schema.class)
              .filter(classInfo -> !classInfo.isEnum())
              .loadClasses();
    }
    for (Class<?> documentedDtoClass : documentedDtoClasses) {
      BY_TYPE.computeIfAbsent(
          documentedDtoClass,
          cls -> {
            final BeanDescription beanDescription =
                objectMapper
                    .getSerializationConfig()
                    .introspect(objectMapper.getTypeFactory().constructType(documentedDtoClass));
            return beanDescription.findProperties().stream()
                .collect(
                    toMap(
                        BeanPropertyDefinition::getName,
                        beanProp -> toDtoField(beanDescription, beanProp)));
          });
      for (Map.Entry<String, FieldDetails> field : BY_TYPE.get(documentedDtoClass).entrySet()) {
        if (!field.getValue().readOnly) {
          MUTABLE_BY_TYPE
              .computeIfAbsent(documentedDtoClass, cls -> new HashSet<>())
              .add(field.getKey());
        }
      }
    }
  }

  private @Nonnull FieldDetails toDtoField(
      @Nonnull BeanDescription beanDescription, @Nonnull BeanPropertyDefinition beanProp) {
    final Schema propSchema = beanProp.getPrimaryMember().getAnnotation(Schema.class);
    final boolean propReadOnly;
    if (propSchema == null) {
      log.warn(
          "Property '{}' of type '{}' has no declared '{}' annotation, setting read-only to {}",
          beanProp.getFullName().getSimpleName(),
          beanDescription.getBeanClass(),
          Schema.class,
          DEFAULT_READ_ONLY);
      propReadOnly = DEFAULT_READ_ONLY;
    } else {
      propReadOnly = propSchema.readOnly();
    }
    return new FieldDetails(propReadOnly);
  }

  private record FieldDetails(boolean readOnly) {}
}
