import { Component, computed, inject, OnInit, Signal, signal } from '@angular/core';
import { Topic } from '../../../../types/domain/topic/topic';
import { LabelComponent } from '../label/label.component';
import { Divider } from 'primeng/divider';
import { RelativeTimePipe } from '../../../pipes/relative-time.pipe';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { DompurifyPipe } from '../../../pipes/dompurify.pipe';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { TopicMessage } from '../../../../types/domain/topic-message/topic-message';
import { TopicMessageComponent } from '../message/topic-message.component';
import { TopicMessageListQuery } from '../../../../api/services/topic-message/query/topic-message-list-query';
import { SortDirection } from '../../../../types/sort-direction';
import { TopicMessageSortField } from '../../../../api/services/topic-message/query/topic-message-sort-rule';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { ChipComponent } from '../../util/chip/chip.component';
import { TopicService } from '../../../../api/services/topic/topic.service';
import { TopicMessageService } from '../../../../api/services/topic-message/topic-message.service';

@Component({
  selector: 'app-topic',
  imports: [
    LabelComponent,
    Divider,
    RelativeTimePipe,
    RouterLink,
    FormsModule,
    DompurifyPipe,
    InfiniteScrollDirective,
    ReactiveFormsModule,
    TopicMessageComponent,
    ChipComponent,
  ],
  templateUrl: './topic.component.html',
  styleUrl: './topic.component.css',
})
export class TopicComponent implements OnInit {
  public readonly topic = signal<Topic | undefined>(undefined);
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly messages = signal<TopicMessage[]>([]);
  private readonly topicService = inject(TopicService);
  private readonly topicMessageService = inject(TopicMessageService);
  private readonly route = inject(ActivatedRoute);
  private readonly messagesQuery: Signal<TopicMessageListQuery>;
  private readonly messagesQueryCursor = signal<string | undefined>(undefined);

  constructor() {
    this.messagesQuery = computed(() => {
      return {
        topicId: this.topic()?.id ?? '',
        sort: [
          {
            sortField: TopicMessageSortField.CreatedAt,
            sortDirection: SortDirection.Desc,
          },
        ],
        cursor: this.messagesQueryCursor(),
      };
    });
  }

  ngOnInit(): void {
    const topicId = this.route.snapshot.paramMap.get('id');
    if (topicId === null) {
      console.warn('Could not obtain topic identifier from current route');
    } else {
      this.topicService.getTopic({ id: topicId }).subscribe(topic => this.topic.set(topic));
    }
    this.messages.set(this.topic()?.rootMessages?.items ?? []);
    this.messagesQueryCursor.set(this.topic()?.rootMessages?.nextCursor);
  }

  loadMoreMessages() {
    const messagesQuery = this.messagesQuery();
    if (messagesQuery.cursor) {
      this.topicMessageService.listTopicMessages(messagesQuery).subscribe(messagesPage => {
        this.messages.update(messages => {
          messages.push(...(messagesPage.items ?? []));
          return messages;
        });
        this.messagesQueryCursor.set(messagesPage.nextCursor);
      });
    }
  }
}
