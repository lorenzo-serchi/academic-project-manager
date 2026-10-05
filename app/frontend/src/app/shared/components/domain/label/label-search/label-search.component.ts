import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { InputText } from 'primeng/inputtext';
import { LabelComponent } from '../label.component';
import { Label } from '../../../../../types/domain/label/label';
import { AutoFocus } from 'primeng/autofocus';

@Component({
  selector: 'app-label-search',
  imports: [FormsModule, InputText, LabelComponent, AutoFocus],
  templateUrl: './label-search.component.html',
  styleUrl: './label-search.component.css',
})
export class LabelSearchComponent {
  public readonly labels = input<Label[]>([]);
  public readonly searchQueryChanged = output<string>();
  public readonly labelClicked = output<Label>();
  protected searchQuery = '';

  protected onSearchQueryChanged(searchQuery: string): void {
    this.searchQueryChanged.emit(searchQuery);
  }

  protected onLabelClicked(label: Label): void {
    this.labelClicked.emit(label);
  }
}
