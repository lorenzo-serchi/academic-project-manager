/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.annotations;

import jakarta.interceptor.InterceptorBinding;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.hibernate.exception.ConstraintViolationException;

/**
 * Used to map exceptions from the persistence layer to application or domain exceptions.
 *
 * <p>The primary intent is to catch instances of {@link ConstraintViolationException} from the
 * domain layer. By doing so, the outer layers may freely use Bean Validation to give feedback to
 * the client.
 */
@InterceptorBinding
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface MapPersistenceExceptions {}
