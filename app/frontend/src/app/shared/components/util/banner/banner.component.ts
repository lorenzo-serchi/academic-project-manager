import { Component, computed, contentChild, input, TemplateRef } from '@angular/core';
import { NgClass } from '@angular/common';

export type BannerSeverity = 'info' | 'warning' | 'error';

@Component({
  selector: 'app-banner',
  imports: [NgClass],
  templateUrl: './banner.component.html',
  styleUrl: './banner.component.css',
})
export class BannerComponent {
  public readonly severity = input<BannerSeverity>('warning');
  protected readonly content = contentChild<TemplateRef<any>>('content');
  protected readonly bannerClass = computed(() => {
    switch (this.severity()) {
      case 'info':
        return 'info-banner';
      case 'warning':
        return 'warning-banner';
      case 'error':
        return 'error-banner';
    }
  });
}
