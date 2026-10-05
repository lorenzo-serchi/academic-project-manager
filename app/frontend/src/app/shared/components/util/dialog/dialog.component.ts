import {
  Component,
  computed,
  contentChild,
  effect,
  inject,
  input,
  OnInit,
  output,
  signal,
  TemplateRef,
  viewChild,
} from '@angular/core';
import { Dialog } from 'primeng/dialog';
import { LayoutService } from '../../../../core/services/layout/layout.service';
import { NgTemplateOutlet } from '@angular/common';

@Component({
  selector: 'app-dialog',
  imports: [Dialog, NgTemplateOutlet],
  templateUrl: './dialog.component.html',
  styleUrl: './dialog.component.css',
})
export class DialogComponent implements OnInit {
  public readonly visible = input<boolean>(false);
  public readonly focusOnShow = input<boolean>(true);
  public readonly visibleChange = output<boolean>();
  public readonly hidden = output<void>();
  public readonly headerRef = contentChild<TemplateRef<unknown>>('header');
  public readonly footerRef = contentChild<TemplateRef<unknown>>('footer');
  protected readonly dialogRef = viewChild<Dialog>('dialog');
  protected maximized = signal(false);
  protected maximizable = computed(() => !this.maximized());
  private readonly screen = inject(LayoutService);

  constructor() {
    effect(() => {
      const dialog = this.dialogRef();
      if (dialog) {
        if (this.screen.smallerThanTablet()) {
          // maximize the dialog
          if (!dialog.maximized) {
            dialog.maximize();
            this.maximized.set(true);
          }
        } else if (dialog.maximized) {
          // minimize the dialog
          dialog.maximize();
          this.maximized.set(false);
        }
      }
    });
  }

  ngOnInit(): void {
    if (this.screen.smallerThanTablet()) {
      this.dialogRef()?.maximize();
    }
  }

  protected onHide() {
    this.hidden.emit();
    this.maximized.set(false);
  }

  protected onMaximize(maximized: boolean) {
    this.maximized.set(maximized);
  }
}
