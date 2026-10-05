/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component } from '@angular/core';
import { ErrorView } from '../error/error.view';

@Component({
  selector: 'app-page-not-found',
  imports: [ErrorView],
  templateUrl: './page-not-found.view.html',
  styleUrl: './page-not-found.view.css',
})
export class PageNotFoundView {}
