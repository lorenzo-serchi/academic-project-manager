import { Injectable } from '@angular/core';
import { RequestStatusDto } from '../../generated/models/request-status-dto';
import { RequestStatus } from '../../../../shared/model/request/request-status';

@Injectable({
  providedIn: 'root',
})
export class RequestStatusMapper {
  toDomain(requestStatusDto: RequestStatusDto): RequestStatus {
    switch (requestStatusDto) {
      case RequestStatusDto.Pending:
        return RequestStatus.Pending;
      case RequestStatusDto.Accepted:
        return RequestStatus.Accepted;
      case RequestStatusDto.Denied:
        return RequestStatus.Denied;
      case RequestStatusDto.Cancelled:
        return RequestStatus.Cancelled;
    }
  }
}
