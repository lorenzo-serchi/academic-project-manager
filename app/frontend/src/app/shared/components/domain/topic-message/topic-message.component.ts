import { Component, inject, input, OnInit, signal } from '@angular/core';
import { Button, ButtonDirective, ButtonIcon, ButtonLabel } from 'primeng/button';
import { Fieldset } from 'primeng/fieldset';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Message as PrimeNgMessage } from 'primeng/message';
import { RelativeTimePipe } from '../../../pipes/relative-time.pipe';
import { Textarea } from 'primeng/textarea';
import { UserCardComponent } from '../../util/user-card/user-card.component';
import { TopicMessage } from '../../../../types/domain/topic-message/topic-message';
import { Topic } from '../../../../types/domain/topic/topic';
import { TopicMessageSortField } from '../../../../api/services/topic-message/query/topic-message-sort-rule';
import { SortDirection } from '../../../../types/sort-direction';
import { TopicMessageListQuery } from '../../../../api/services/topic-message/query/topic-message-list-query';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { TopicMessageService } from '../../../../api/services/topic-message/topic-message.service';

@Component({
  selector: 'app-message',
  imports: [
    Button,
    Fieldset,
    FormsModule,
    PrimeNgMessage,
    ReactiveFormsModule,
    RelativeTimePipe,
    Textarea,
    UserCardComponent,
    ButtonLabel,
    ButtonDirective,
    ButtonIcon,
  ],
  templateUrl: './topic-message.component.html',
  styleUrl: './topic-message.component.css',
})
export class TopicMessageComponent implements OnInit {
  messageText: string | undefined;
  submitted = signal(false);
  parentMessage = signal<TopicMessage | undefined>(undefined);
  readonly message = input.required<TopicMessage>();
  readonly topic = input.required<Topic>();
  readonly replyFormActive = signal<boolean>(false);
  readonly answerable = input.required<boolean>();
  repliesQuery!: TopicMessageListQuery;
  replies = signal<TopicMessage[]>([]);
  // FIXME [bug] workaround as computed does not work... why?
  readonly missingReplies = signal<number>(0);
  protected readonly MaterialSymbol = MaterialSymbol;
  private firstRepliesLoaded = false;
  private readonly topicMessageService = inject(TopicMessageService);

  ngOnInit(): void {
    this.repliesQuery = {
      parentMessageId: this.message().id,
      topicId: this.topic().id,
      limit: 2,
      sort: [
        {
          sortField: TopicMessageSortField.CreatedAt,
          sortDirection: SortDirection.Asc,
        },
      ],
    };
    // FIXME [bug] workaround as computed does not work... why?
    this.missingReplies.set(this.message().replyCount);
  }

  setParentMessage(message: TopicMessage | undefined) {
    this.parentMessage.set(message);
    if (message) {
      this.replyFormActive.set(true);
    } else {
      this.replyFormActive.set(false);
    }
  }

  submitReply() {
    this.submitted.set(true);
    if (this.messageText !== undefined) {
      this.topicMessageService
        .createTopicMessage({
          topicId: this.topic().id,
          parentMessageId: this.message().id,
          text: this.messageText,
        })
        .subscribe(reply => {
          this.replyFormActive.set(false);
          this.replies.update(replies => {
            replies.push(reply);
            return replies;
          });
        });
    }
    this.messageText = undefined;
  }

  loadMoreReplies() {
    if (this.repliesQuery.cursor || !this.firstRepliesLoaded) {
      this.topicMessageService.listTopicMessages(this.repliesQuery).subscribe(messagesPage => {
        this.firstRepliesLoaded = true;
        this.replies.update(replies => {
          replies.push(...(messagesPage.items ?? []));
          return replies;
        });
        this.repliesQuery.cursor = messagesPage.nextCursor;
        // FIXME [bug] workaround as computed does not work... why?
        this.missingReplies.set(this.message().replyCount - this.replies().length);
      });
    }
  }
}
