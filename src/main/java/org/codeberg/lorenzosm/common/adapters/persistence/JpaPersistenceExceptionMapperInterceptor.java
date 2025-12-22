/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.OptimisticLockException;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.exceptions.ApplicationException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;

/*
 * FIXME: [portability] using Hibernate specific exceptions:
 *  org.hibernate.exception.ConstraintViolationException
 *  org.hibernate.exception.ConstraintViolationException.ConstraintKind
 */
@Interceptor
@MapPersistenceExceptions
public class JpaPersistenceExceptionMapperInterceptor {

  @AroundInvoke
  public Object mapExceptions(InvocationContext invocationContext) throws Exception {
    try {
      return invocationContext.proceed();
    } catch (ConstraintViolationException e) {
      if (e.getKind() == ConstraintKind.UNIQUE) {
        throw EntityExistsException.ofGeneric();
      } else {
        throw ApplicationException.ofPersistence(e);
      }
    } catch (OptimisticLockException e) {
      throw ApplicationException.ofConcurrency(e);
    } catch (Exception e) {
      if (e instanceof DomainException
          || e instanceof EntityNotFoundException
          || e instanceof EntityExistsException) {
        throw e;
      } else {
        throw ApplicationException.ofPersistence(e);
      }
    }
  }
}
