/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.errormapping;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.OptimisticLockException;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationException;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import org.hibernate.exception.ConstraintViolationException;

/*
 * FIXME [portability] using Hibernate specific exceptions:
 *  org.hibernate.exception.ConstraintViolationException
 */
@Interceptor
@Priority(Interceptor.Priority.PLATFORM_BEFORE)
@MapPersistenceExceptions
public class JpaPersistenceExceptionMapperInterceptor {

  private final HibernateConstraintViolationMapper hibernateConstraintViolationMapper;

  @Inject
  public JpaPersistenceExceptionMapperInterceptor(
      HibernateConstraintViolationMapper hibernateConstraintViolationMapper) {
    this.hibernateConstraintViolationMapper = hibernateConstraintViolationMapper;
  }

  @AroundInvoke
  public Object mapExceptions(InvocationContext invocationContext) throws Exception {
    try {
      return invocationContext.proceed();
    } catch (DomainException e) {
      throw e;
    } catch (Exception e) {
      if (e.getCause() != null) {
        switch (e.getCause()) {
          case ConstraintViolationException cve ->
              throw hibernateConstraintViolationMapper.toApplicationException(cve);
          case OptimisticLockException ole -> throw ApplicationException.ofConcurrency(ole);
          default -> throw ApplicationException.ofPersistence(e);
        }
      } else {
        throw ApplicationException.ofPersistence(e);
      }
    }
  }
}
