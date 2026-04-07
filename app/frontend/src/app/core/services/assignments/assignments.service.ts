import { inject, Injectable } from '@angular/core';
import { AssignmentsApi } from '../../api/generated/services';
import { AssignmentMapper } from '../../api/mappers/assignment/assignment.mapper';
import { map, Observable } from 'rxjs';
import { Assignment } from '../../../shared/model/assignment/assignment';
import { Page } from '../../../shared/model/page';
import { AssignmentSummary } from '../../../shared/model/assignment/assignment-summary';
import { ListAssignments$Params } from '../../api/generated/fn/assignments/list-assignments';
import { ListAssignmentsQuery } from '../../../shared/model/assignment/list-assignments-query';

@Injectable({
  providedIn: 'root',
})
export class AssignmentsService {
  private readonly assignmentsApi = inject(AssignmentsApi);
  private readonly assignmentMapper = inject(AssignmentMapper);

  listAssignments(query: ListAssignmentsQuery): Observable<Page<AssignmentSummary>> {
    const params: ListAssignments$Params | undefined = this.assignmentMapper.toDto(query);
    return this.assignmentsApi.listAssignments(params).pipe(
      map(assignmentsPageDto => {
        return this.assignmentMapper.toDomainPage(assignmentsPageDto);
      }),
    );
  }

  getAssignment(id: string): Observable<Assignment> {
    return this.assignmentsApi
      .getAssignment({ id: id })
      .pipe(map(assignmentDto => this.assignmentMapper.toDomain(assignmentDto)));
  }
}
