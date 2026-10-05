import { Component, input, output, viewChild } from '@angular/core';
import { Ripple } from 'primeng/ripple';
import { Menu } from 'primeng/menu';
import { MenuItem } from 'primeng/api';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-menu',
  imports: [Ripple, Menu, RouterLink],
  templateUrl: './menu.component.html',
  styleUrl: './menu.component.css',
})
export class MenuComponent {
  public readonly model = input<MenuItem[]>([]);
  public readonly popup = input<boolean>();
  public readonly onShow = output<any>();
  public readonly onHide = output<any>();
  public readonly onBlur = output<Event>();
  public readonly onFocus = output<Event>();
  private readonly menu = viewChild.required<Menu>('menu');

  public toggle(event: Event): void {
    this.menu().toggle(event);
  }

  public show(event: any): void {
    this.menu().show(event);
  }

  public hide(): void {
    this.menu().hide();
  }
}
