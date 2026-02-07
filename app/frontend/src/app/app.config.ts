/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import {
  AutoRefreshTokenService,
  INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
  includeBearerTokenInterceptor,
  provideKeycloak,
  UserActivityService,
  withAutoRefreshToken,
} from 'keycloak-angular';
import { providePrimeNG } from 'primeng/config';
import Aura from '@primeuix/themes/aura';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { definePreset } from '@primeuix/themes';
import { errorInterceptor } from './core/interceptors/error.interceptor';
import { MessageService } from 'primeng/api';

const myPreset = definePreset(Aura);

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes, withComponentInputBinding()),
    provideKeycloak({
      config: {
        url: 'http://localhost:8080',
        realm: 'dev',
        clientId: 'angular',
      },
      initOptions: {
        onLoad: 'check-sso',
        silentCheckSsoRedirectUri: `${globalThis.location.origin}/silent-check-sso.html`,
        enableLogging: true,
      },
      features: [
        withAutoRefreshToken({
          sessionTimeout: 600000,
        }),
      ],
      providers: [AutoRefreshTokenService, UserActivityService],
    }),
    provideHttpClient(withInterceptors([includeBearerTokenInterceptor, errorInterceptor])),
    {
      provide: INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
      useValue: [
        {
          urlPattern: /.*/,
        },
      ],
    },
    providePrimeNG({
      theme: {
        preset: myPreset,
      },
    }),
    MessageService,
  ],
};
