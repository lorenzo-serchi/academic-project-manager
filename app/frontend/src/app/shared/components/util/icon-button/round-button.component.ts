import { Component, input, OnInit, output, signal } from '@angular/core';
import { Button, ButtonPassThrough, ButtonSeverity } from 'primeng/button';
import { MaterialSymbol } from '../../../../types/material-symbol';

// FIXME [maintainability] remove (unused)
@Component({
  selector: 'app-round-button',
  imports: [Button],
  templateUrl: './round-button.component.html',
  styleUrl: './round-button.component.css',
})
export class RoundButtonComponent implements OnInit {
  public readonly text = input<boolean>();
  public readonly ariaLabel = input<string>();
  public readonly size = input<'small' | 'large'>();
  public readonly style = input<Record<string, any> | null | undefined>();
  public readonly styleClass = input<string | undefined>();
  public readonly severity = input<ButtonSeverity>();
  public readonly dt = input<object>();
  public readonly pt = input<ButtonPassThrough<Button>>();
  public readonly disabled = input<boolean>();
  public readonly onClick = output<MouseEvent>();
  public readonly onFocus = output<FocusEvent>();
  public readonly onBlur = output<FocusEvent>();
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly _pt = signal<ButtonPassThrough | undefined>(undefined);

  private readonly customPt: ButtonPassThrough<Button> = {
    root: 'p-2! aspect-square',
  };
  ngOnInit(): void {
    this._pt.set({
      ...this.customPt,
      ...this.pt(),
    });
  }
}
