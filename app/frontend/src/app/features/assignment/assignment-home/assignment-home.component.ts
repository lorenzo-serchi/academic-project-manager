import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Fieldset } from 'primeng/fieldset';
import { ActivatedRoute } from '@angular/router';
import { Assignment } from '../../../shared/model/assignment/assignment';
import { UserCardComponent } from '../../../shared/components/user-card/user-card.component';
import { Divider } from 'primeng/divider';

@Component({
  selector: 'app-assignment-home',
  imports: [Fieldset, UserCardComponent, Divider],
  templateUrl: './assignment-home.component.html',
  styleUrl: './assignment-home.component.css',
})
export class AssignmentHomeComponent implements OnInit {
  readonly teamCollaborators = computed(() => {
    return this.assignment()?.team?.members.filter(tm => tm.leader === false) ?? [];
  });
  readonly teamLeader = computed(() => {
    return this.assignment()?.team?.members.find(tm => tm.leader === true);
  });
  readonly advisors = computed(() => {
    return this.assignment()?.advisors ?? [];
  });
  readonly assignment = signal<Assignment | undefined>(undefined);
  private readonly route = inject(ActivatedRoute);

  ngOnInit(): void {
    this.assignment.set(this.route.parent?.snapshot.data['assignment'] as Assignment);
  }
}
