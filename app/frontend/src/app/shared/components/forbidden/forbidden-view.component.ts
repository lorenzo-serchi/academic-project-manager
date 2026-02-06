/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component } from '@angular/core';
import { ErrorView } from '../error/error.view';

@Component({
  selector: 'app-forbidden',
  imports: [ErrorView],
  templateUrl: './forbidden.view.html',
  styleUrl: './forbidden.view.css',
})
export class ForbiddenView {}
