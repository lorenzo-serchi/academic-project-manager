import { Component, computed, input } from '@angular/core';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { NgClass } from '@angular/common';

export type ChipSeverity = 'success' | 'warning' | 'danger';

@Component({
  selector: 'app-chip',
  imports: [NgClass],
  templateUrl: './chip.component.html',
  styleUrl: './chip.component.css',
})
export class ChipComponent {
  public icon = input<MaterialSymbol>();
  public label = input<string>();
  public type = input<'status' | 'other'>('status');
  public severity = input<ChipSeverity>('success');
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly chipClass = computed(() => {
    if (this.type() === 'status') {
      switch (this.severity()) {
        case 'success':
          return 'success-chip';
        case 'warning':
          return 'warning-chip';
        case 'danger':
          return 'danger-chip';
      }
    }
    return 'none';
  });
}
