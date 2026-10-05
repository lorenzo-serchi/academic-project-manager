import { Component, input } from '@angular/core';
import { ButtonDirective } from 'primeng/button';
import { Card } from 'primeng/card';
import { RouterLink } from '@angular/router';

export interface ErrorAction {
  label: string;
  link: string;
}

@Component({
  selector: 'app-error',
  imports: [ButtonDirective, Card, RouterLink],
  templateUrl: './error.view.html',
  styleUrl: './error.view.css',
})
export class ErrorView {
  statusCode = input<number>();
  statusMessage = input<string>();
  serverMessage = input<string>();
  actions = input<ErrorAction[]>();
}
