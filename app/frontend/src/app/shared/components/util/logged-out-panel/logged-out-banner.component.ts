import { Component, contentChild, inject, OnInit, signal, TemplateRef } from '@angular/core';
import { ButtonDirective } from 'primeng/button';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { AuthService } from '../../../../core/services/auth/auth.service';
import { NgTemplateOutlet } from '@angular/common';
import { BannerComponent } from '../banner/banner.component';

@Component({
  selector: 'app-logged-out-banner',
  imports: [ButtonDirective, NgTemplateOutlet, BannerComponent],
  templateUrl: './logged-out-banner.component.html',
  styleUrl: './logged-out-banner.component.css',
})
export class LoggedOutBannerComponent implements OnInit {
  protected readonly text = contentChild<TemplateRef<any>>('text');
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly signUpLink = signal<string | undefined>(undefined);
  protected readonly signInLink = signal<string | undefined>(undefined);
  private readonly authService = inject(AuthService);

  ngOnInit(): void {
    this.authService.createSignupUrl().then(url => this.signUpLink.set(url));
    this.authService.createLoginUrl().then(url => this.signInLink.set(url));
  }
}
