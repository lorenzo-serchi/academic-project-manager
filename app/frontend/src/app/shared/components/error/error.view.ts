import { Component, input } from '@angular/core';
import { ButtonDirective } from 'primeng/button';
import { Card } from 'primeng/card';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-error',
  imports: [ButtonDirective, Card, RouterLink],
  templateUrl: './error.view.html',
  styleUrl: './error.view.css',
})
export class ErrorView {
  statusCode = input.required<number>();
  statusMessage = input.required<string>();
  serverMessage = input.required<string>();
}
