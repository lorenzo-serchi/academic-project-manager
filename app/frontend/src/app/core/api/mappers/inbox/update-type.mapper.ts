import { Injectable } from '@angular/core';
import { UpdateTypeDto } from '../../generated/models/update-type-dto';
import { UpdateType } from '../../../../shared/model/inbox/update-type';

@Injectable({
  providedIn: 'root',
})
export class UpdateTypeMapper {
  toDomain(updateType: UpdateTypeDto): UpdateType {
    switch (updateType) {
      case UpdateTypeDto.TeamVerificationRequested:
        return UpdateType.TeamVerificationRequested;
      case UpdateTypeDto.TaskAssignmentRequested:
        return UpdateType.TaskAssignmentRequested;
      case UpdateTypeDto.AssignmentProgressReviewRequested:
        return UpdateType.AssignmentProgressReviewRequested;
      case UpdateTypeDto.TeamJoinRequested:
        return UpdateType.TeamJoinRequested;
      case UpdateTypeDto.RequestDenied:
        return UpdateType.RequestDenied;
      case UpdateTypeDto.RequestAccepted:
        return UpdateType.RequestAccepted;
      case UpdateTypeDto.RequestCancelled:
        return UpdateType.RequestCancelled;
      case UpdateTypeDto.TeamVerified:
        return UpdateType.TeamVerified;
      case UpdateTypeDto.AssignmentCreated:
        return UpdateType.AssignmentCreated;
      case UpdateTypeDto.AssignmentProgressReviewed:
        return UpdateType.AssignmentProgressReviewed;
      case UpdateTypeDto.StudentJoinedSpace:
        return UpdateType.StudentJoinedSpace;
      case UpdateTypeDto.AssignmentMilestoneCreated:
        return UpdateType.AssignmentMilestoneCreated;
      case UpdateTypeDto.TopicCreated:
        return UpdateType.TopicCreated;
      case UpdateTypeDto.ResourceCreated:
        return UpdateType.ResourceCreated;
    }
  }
}
