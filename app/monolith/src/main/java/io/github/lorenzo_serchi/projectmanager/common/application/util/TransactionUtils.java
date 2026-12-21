/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.function.Supplier;

@Dependent
public class TransactionUtils {

  @Transactional(value = TxType.REQUIRES_NEW)
  public void runInNewTransaction(@Nonnull Runnable runnable) {
    runnable.run();
  }

  @Transactional(value = TxType.REQUIRES_NEW)
  public <T> T runInNewTransaction(@Nonnull Supplier<T> supplier) {
    return supplier.get();
  }
}
