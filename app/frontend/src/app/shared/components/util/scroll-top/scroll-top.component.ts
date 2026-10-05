import { Component, input, signal } from '@angular/core';
import { ButtonDirective } from 'primeng/button';
import { MaterialSymbol } from '../../../../types/material-symbol';

@Component({
  host: {
    '(window:scroll)': 'onScroll()',
  },
  selector: 'app-scroll-top',
  imports: [ButtonDirective],
  templateUrl: './scroll-top.component.html',
  styleUrl: './scroll-top.component.css',
})
export class ScrollTopComponent {
  public threshold = input<number>(400);
  protected visible = signal<boolean>(false);
  protected readonly MaterialSymbol = MaterialSymbol;

  // TODO [feature] set target to nearest scroll container parent by default...
  protected onClick() {
    window.scroll({
      top: 0,
      behavior: 'smooth',
    });
  }

  protected onScroll() {
    if (this.shouldBeVisible(window.scrollY)) {
      this.visible.set(true);
    } else {
      this.visible.set(false);
    }
  }

  private shouldBeVisible(scrollY: number): boolean {
    return scrollY > this.threshold();
  }
}
