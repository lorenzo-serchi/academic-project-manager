import { Component, computed, inject, input, OnInit, output } from '@angular/core';
import { ResourceComment } from '../../../../types/domain/resource-comment/resource-comment';
import { RelativeTimePipe } from '../../../pipes/relative-time.pipe';
import { UserCardComponent } from '../../util/user-card/user-card.component';
import { Card } from 'primeng/card';
import { Team } from '../../../../types/domain/team/team';
import { SpaceRole } from '../../../../types/domain/space-member/space-role';
import { Button } from 'primeng/button';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Textarea } from 'primeng/textarea';
import { ResourceCommentService } from '../../../../api/services/resource-comment/resource-comment.service';

@Component({
  selector: 'app-comment',
  imports: [
    RelativeTimePipe,
    UserCardComponent,
    Card,
    Button,
    ReactiveFormsModule,
    Textarea,
    FormsModule,
  ],
  templateUrl: './resource-comment.component.html',
  styleUrl: './resource-comment.component.css',
})
export class ResourceCommentComponent implements OnInit {
  comment = input.required<ResourceComment>();
  commentChange = output<ResourceComment>();
  readonly team = input.required<Team>();
  deletionRequested = output<void>();
  isEditingText = false;
  updatedText: string | undefined;
  protected readonly MaterialSymbol = MaterialSymbol;
  private readonly resourceCommentService = inject(ResourceCommentService);
  private readonly teamLeader = computed(() => this.team().leader);
  readonly creatorRole = computed(() => {
    const creator = this.comment().creator;
    const spaceRole = creator.role;
    if (spaceRole === SpaceRole.Candidate && this.teamLeader().id === creator.user?.id) {
      return 'leader';
    } else {
      return spaceRole;
    }
  });

  ngOnInit() {
    this.updatedText = this.comment().text;
  }

  onDelete() {
    this.deletionRequested.emit();
  }

  startEditingText() {
    this.isEditingText = true;
  }

  stopEditingText() {
    this.isEditingText = false;
    this.updatedText = this.comment().text;
  }

  updateText() {
    if (this.comment().text === this.updatedText) {
      this.isEditingText = false;
    } else if (this.updatedText !== undefined) {
      this.resourceCommentService
        .updateResourceComment(this.comment().id, { text: this.updatedText })
        .subscribe(updatedComment => {
          this.commentChange.emit(updatedComment);
          this.isEditingText = false;
        });
    }
  }
}
