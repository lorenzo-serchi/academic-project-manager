import { Component, input } from '@angular/core';
import { Assignment } from '../../shared/model/assignment/assignment';
import { Tab, TabList, Tabs } from 'primeng/tabs';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MenuItem, PrimeIcons } from 'primeng/api';

@Component({
  selector: 'app-assignment',
  imports: [Tab, TabList, Tabs, RouterOutlet, RouterLinkActive, RouterLink],
  templateUrl: './assignment.component.html',
  styleUrl: './assignment.component.css',
})
export class AssignmentComponent {
  readonly assignment = input.required<Assignment>();
  readonly tabs: MenuItem[] = [
    {
      routerLink: './home',
      icon: PrimeIcons.HOME,
      label: 'Home',
    },
    {
      routerLink: './resources',
      icon: PrimeIcons.FOLDER,
      label: 'Resources',
    },
    {
      routerLink: './topics',
      icon: PrimeIcons.COMMENTS,
      label: 'Topics',
    },
  ];
}
