import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { InputText } from 'primeng/inputtext';
import { AutoFocus } from 'primeng/autofocus';
import { InputGroup } from 'primeng/inputgroup';
import { InputGroupAddon } from 'primeng/inputgroupaddon';
import { Button } from 'primeng/button';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { count } from 'rxjs';

@Component({
  selector: 'app-search-bar',
  imports: [FormsModule, InputText, AutoFocus, InputGroup, InputGroupAddon, Button],
  templateUrl: './search-bar.component.html',
  styleUrl: './search-bar.component.css',
})
export class SearchBarComponent {
  readonly placeholder = input.required<string>();
  querySubmitted = output<string>();
  searchQuery: string | undefined;
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly count = count;

  onSubmit() {
    this.querySubmitted.emit(this.searchQuery ?? '');
  }
}
