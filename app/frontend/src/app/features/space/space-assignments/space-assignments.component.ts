import {
  Component,
  computed,
  effect,
  inject,
  OnInit,
  Signal,
  signal,
  viewChild,
  WritableSignal,
} from '@angular/core';
import { TableModule } from 'primeng/table';
import { SortDirection } from '../../../types/sort-direction';
import { FormsModule } from '@angular/forms';
import { SearchBarComponent } from '../../../shared/components/util/search-bar/search-bar.component';
import { Label } from '../../../types/domain/label/label';
import { Card } from 'primeng/card';
import { Fieldset } from 'primeng/fieldset';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { Tooltip } from 'primeng/tooltip';
import { RouterLink } from '@angular/router';
import { RelativeTimePipe } from '../../../shared/pipes/relative-time.pipe';
import { Knob } from 'primeng/knob';
import { DompurifyPipe } from '../../../shared/pipes/dompurify.pipe';
import { MaterialSymbol } from '../../../types/material-symbol';
import { Popover } from 'primeng/popover';
import { LabelSearchComponent } from '../../../shared/components/domain/label/label-search/label-search.component';
import { ButtonDirective } from 'primeng/button';
import { LabelComponent } from '../../../shared/components/domain/label/label.component';
import { ActiveSpaceStore } from '../../../core/stores/space/active-space.store';
import { LabelService } from '../../../api/services/label/label.service';
import { Assignment } from '../../../types/domain/assignment/assignment';
import { AssignmentService } from '../../../api/services/assignment/assignment.service';
import { AssignmentListQuery } from '../../../api/services/assignment/query/assignment-list-query';
import { AssignmentSortField } from '../../../api/services/assignment/query/assignment-sort-rule';
import { AssignmentListOptionalField } from '../../../api/services/assignment/query/assignment-list-optional-field';

@Component({
  selector: 'app-space-assignments',
  imports: [
    TableModule,
    FormsModule,
    SearchBarComponent,
    Card,
    Fieldset,
    InfiniteScrollDirective,
    Tooltip,
    RouterLink,
    RelativeTimePipe,
    Knob,
    DompurifyPipe,
    Popover,
    LabelSearchComponent,
    ButtonDirective,
    LabelComponent,
  ],
  templateUrl: './space-assignments.component.html',
  styleUrl: './space-assignments.component.css',
})
export class SpaceAssignmentsComponent implements OnInit {
  readonly availableLabelsToFilterBy = signal<Label[]>([]);
  readonly availableLabelsToFilterBySearchQuery = signal<string | undefined>(undefined);
  readonly space = inject(ActiveSpaceStore).space;
  // common filters
  textSearchQueryFilter = signal<string | undefined>(undefined);
  labelsFilteredBy = signal<Label[]>([]);
  readonly availableLabelsToFilterByPopover = viewChild.required<Popover>('labelsPopover');
  // active assignments
  readonly activeAssignments = signal<Assignment[]>([]);
  // FIXME [maintainability]
  protected readonly labelIdsFilteredBy = computed(() => [
    ...this.labelsFilteredBy().map(l => l.id),
  ]);
  readonly availableLabelsToFilterByQuery = computed(() => {
    return {
      name_contains: this.availableLabelsToFilterBySearchQuery(),
      space_id: this.space()?.id,
      id_not_in: this.labelIdsFilteredBy(),
      limit: 20,
    };
  });
  protected readonly MaterialSymbol = MaterialSymbol;
  private availableLabelsToFilterByDebounceTimer?: ReturnType<typeof setTimeout>;
  private readonly availableLabelsToFilterByDebounceTimout = 300;
  private labelsCursor: string | undefined = undefined;
  private readonly labelService = inject(LabelService);
  private labelsInitialized = false;
  private readonly assignmentService = inject(AssignmentService);
  private readonly activeAssignmentsCursor = signal<string | undefined>(undefined);
  private readonly activeAssignmentsQuery: Signal<AssignmentListQuery>;

  constructor() {
    const commonQueryParams: Signal<AssignmentListQuery> = computed(() => {
      return {
        text_search_query: this.textSearchQueryFilter(),
        labelIn: this.labelIdsFilteredBy(),
        sortRules: [
          {
            sortField: AssignmentSortField.LastActiveAt,
            sortDirection: SortDirection.Desc,
          },
        ],
        limit: 10,
      };
    });
    this.activeAssignmentsQuery = computed(() => {
      return {
        ...commonQueryParams(),
        active: true,
        nextCursor: this.activeAssignmentsCursor(),
        fieldsToInclude: [AssignmentListOptionalField.Task],
      };
    });
    effect(() => {
      this.loadActiveAssignments();
    });
  }

  ngOnInit() {
    this.loadActiveAssignments();
  }

  onAvailableLabelsToFilterBySearchQueryChange(searchQuery: string) {
    this.availableLabelsToFilterBySearchQuery.set(searchQuery);
    clearTimeout(this.availableLabelsToFilterByDebounceTimer);
    this.availableLabelsToFilterByDebounceTimer = setTimeout(() => {
      this.loadAvailableLabelsToFilterBy();
    }, this.availableLabelsToFilterByDebounceTimout);
  }

  onTextSearchQuerySubmitted(textSearchQuery: string) {
    this.textSearchQueryFilter.set(textSearchQuery);
    this.reloadAssignments();
  }

  showLabelsPopover(event: Event) {
    if (!this.labelsInitialized) {
      this.loadAvailableLabelsToFilterBy();
    }
    this.availableLabelsToFilterByPopover().show(event);
  }

  addLabelFilter(label: Label) {
    if (!this.labelsFilteredBy().some(l => l.id === label.id)) {
      this.labelsFilteredBy.update(labelsFilteredBy => [...labelsFilteredBy, label]);
      this.availableLabelsToFilterBy.update(availableLabelsToFilterBy => {
        const i = availableLabelsToFilterBy.findIndex(l => l.id === label.id);
        availableLabelsToFilterBy.splice(i, 1);
        return [...availableLabelsToFilterBy];
      });
    }
    this.availableLabelsToFilterByPopover().hide();
  }

  removeLabelFilter(label: Label) {
    if (this.labelsFilteredBy().some(l => l.id === label.id)) {
      this.labelsFilteredBy.update(labelFilter => {
        const i = labelFilter.findIndex(l => l.id === label.id);
        labelFilter.splice(i, 1);
        return [...labelFilter];
      });
      this.availableLabelsToFilterBy.update(availableLabelsToFilterBy => [
        ...availableLabelsToFilterBy,
        label,
      ]);
    }
  }

  loadMoreActiveAssignments() {
    this._loadMoreAssignments(
      this.activeAssignmentsQuery,
      this.activeAssignments,
      this.activeAssignmentsCursor,
    );
  }

  protected loadAvailableLabelsToFilterBy(): void {
    this.labelService.listLabels(this.availableLabelsToFilterByQuery()).subscribe(labelsPage => {
      this.availableLabelsToFilterBy.set(labelsPage.items ?? []);
      this.labelsCursor = labelsPage.nextCursor;
      this.labelsInitialized = true;
    });
  }

  private reloadAssignments() {
    this.loadActiveAssignments();
  }

  private loadActiveAssignments() {
    this._loadAssignments(
      this.activeAssignmentsQuery,
      this.activeAssignments,
      this.activeAssignmentsCursor,
    );
  }

  private _loadAssignments(
    query: Signal<AssignmentListQuery>,
    assignments: WritableSignal<Assignment[]>,
    cursor: WritableSignal<string | undefined>,
  ) {
    cursor.set(undefined);
    this.assignmentService.listAssignments(query()).subscribe(assignmentsPage => {
      assignments.set(assignmentsPage.items ?? []);
      cursor.set(assignmentsPage.nextCursor);
    });
  }

  private _loadMoreAssignments(
    query: Signal<AssignmentListQuery>,
    assignments: WritableSignal<Assignment[]>,
    cursor: WritableSignal<string | undefined>,
  ) {
    this.assignmentService.listAssignments(query()).subscribe(assignmentsPage => {
      assignments.update(assignments => [...assignments, ...(assignmentsPage.items ?? [])]);
      cursor.set(assignmentsPage.nextCursor);
    });
  }
}
