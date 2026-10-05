import { ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { Topic } from '../../../../types/domain/topic/topic';
import { TopicService } from '../../../../api/services/topic/topic.service';

export const topicResolver: ResolveFn<Topic> = route => {
  const topicService = inject(TopicService);
  // FIXME [maintainability] find a more robust way to handle 'null'
  const topicId = route.paramMap.get('id') ?? '';
  return topicService.getTopic({ id: topicId });
};
