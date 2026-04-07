import { Component, inject, OnInit, signal } from '@angular/core';
import { TableModule } from 'primeng/table';
import { AssignmentSummary } from '../../../../shared/model/assignment/assignment-summary';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AssignmentsService } from '../../../../core/services/assignments/assignments.service';
import { Page } from '../../../../shared/model/page';
import { SortDirection } from '../../../../shared/model/sort-direction';
import { ListAssignmentsQuery } from '../../../../shared/model/assignment/list-assignments-query';
import { AssignmentSortField } from '../../../../shared/model/assignment/assignment-sort-rule';
import { FormsModule } from '@angular/forms';
import { Slider } from 'primeng/slider';
import { RelativeTimePipe } from '../../../../core/pipes/relative-time.pipe';
import { ProgressBar } from 'primeng/progressbar';
import { ButtonDirective } from 'primeng/button';

@Component({
  selector: 'app-space-assignments',
  imports: [
    TableModule,
    FormsModule,
    Slider,
    RelativeTimePipe,
    ProgressBar,
    RouterLink,
    ButtonDirective,
  ],
  templateUrl: './space-assignments.component.html',
  styleUrl: './space-assignments.component.css',
})
export class SpaceAssignmentsComponent implements OnInit {
  spaceId = signal('');
  assignments = signal<AssignmentSummary[]>([]);
  progressRange: number[] = [0, 100];
  private readonly assignmentsLimit = 10;
  private readonly route = inject(ActivatedRoute);
  private readonly assignmentsService = inject(AssignmentsService);
  private readonly query: ListAssignmentsQuery = {
    sort: [
      {
        sortField: AssignmentSortField.LastActiveAt,
        sortDirection: SortDirection.Desc,
      },
    ],
  };

  ngOnInit() {
    this.spaceId.set(this.route.snapshot.parent?.paramMap.get('id') ?? '');
    // TODO improve UX on error
    if (!this.spaceId) throw new Error('Space id not found');
    this.loadAssignments();
  }

  loadAssignments() {
    console.log('loading assignments');
    this.clearData();
    this._loadAssignments(this.query);
  }

  setProgressFilter() {
    console.log('setProgressFilter');
  }

  private clearData() {
    this.query.cursor = undefined;
    this.assignments.set([]);
  }

  private _loadAssignments(query: ListAssignmentsQuery) {
    query.space_id_in = [this.spaceId()];
    query.limit = this.assignmentsLimit;
    this.assignmentsService.listAssignments(query).subscribe({
      next: (page: Page<AssignmentSummary>) => {
        this.assignments.update(assignments => {
          assignments.push(...(page.data ?? []));
          return assignments;
        });
        this.query.cursor = page.nextCursor;
      },
    });
  }
}
