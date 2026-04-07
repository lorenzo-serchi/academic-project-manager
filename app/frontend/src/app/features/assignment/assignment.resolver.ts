import { ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { AssignmentsService } from '../../core/services/assignments/assignments.service';
import { Assignment } from '../../shared/model/assignment/assignment';

export const assignmentResolver: ResolveFn<Assignment> = route => {
  const assignmentService = inject(AssignmentsService);
  // FIXME: find a more robust way to handle 'null'
  const assignmentId = route.paramMap.get('id') ?? '';
  return assignmentService.getAssignment(assignmentId);
};
