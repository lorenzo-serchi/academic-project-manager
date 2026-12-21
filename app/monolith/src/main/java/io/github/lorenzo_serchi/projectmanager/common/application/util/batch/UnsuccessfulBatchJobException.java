/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util.batch;

import jakarta.annotation.Nonnull;

public class UnsuccessfulBatchJobException extends RuntimeException {
  private final BatchJob batchJob;

  public UnsuccessfulBatchJobException(@Nonnull BatchJob batchJob) {
    super(batchJob.toString());
    this.batchJob = batchJob;
  }

  public @Nonnull BatchJob getBatchJob() {
    return batchJob;
  }
}
