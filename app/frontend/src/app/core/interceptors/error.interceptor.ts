/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MessageService } from 'primeng/api';
import { catchError, throwError } from 'rxjs';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const messageService = inject(MessageService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const message = getUserFriendlyMessage(error);

      console.error('[HTTP Error]', error);
      messageService.add({
        severity: 'error',
        summary: 'Error',
        detail: message,
      });

      return throwError(() => error);
    }),
  );
};

function getUserFriendlyMessage(error: HttpErrorResponse): string {
  if (error.error instanceof ErrorEvent) {
    return `Client Error: ${error.error.message}`;
  }

  console.log(error.error?.detail);
  const serverMessage = formatServerMessage(error.error?.detail);
  switch (error.status) {
    case 400:
      return serverMessage || 'Invalid request';
    case 401:
      return serverMessage || 'Please log in again';
    case 403:
      return serverMessage || 'Access denied';
    case 404:
      return serverMessage || 'Not found';
    case 500:
      return serverMessage || 'Server error — try again later';
    default:
      return serverMessage || `Something went wrong`;
  }
}

function formatServerMessage(message: string | undefined): string | undefined {
  if (!message) return message;
  return message?.toLocaleLowerCase().charAt(0).toUpperCase() + message?.slice(1);
}
