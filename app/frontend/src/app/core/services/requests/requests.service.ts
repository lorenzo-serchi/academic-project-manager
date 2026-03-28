import { inject, Injectable } from '@angular/core';
import { RequestMapper } from '../../api/mappers/requests/request.mapper';
import { RequestsApi } from '../../api/generated/services';
import { CreateRequest$Params } from '../../api/generated/fn/requests/create-request';
import { map, Observable } from 'rxjs';
import { AppRequest } from '../../../shared/model/request/app-request';
import { TaskAssignmentRequest } from '../../../shared/model/task/task-assignment-request';

@Injectable({
  providedIn: 'root',
})
export class RequestsService {
  private readonly requestsApi = inject(RequestsApi);
  private readonly requestMapper = inject(RequestMapper);

  requestTaskAssignment(request: TaskAssignmentRequest): Observable<AppRequest> {
    const params: CreateRequest$Params =
      this.requestMapper.toTaskAssignmentRequestCreationDto(request);
    return this.requestsApi.createRequest(params).pipe(
      map(requestDto => {
        return this.requestMapper.toDomain(requestDto);
      }),
    );
  }
}
