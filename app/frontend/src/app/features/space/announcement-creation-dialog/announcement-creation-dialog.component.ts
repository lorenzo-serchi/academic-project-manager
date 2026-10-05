import { Component, inject, input, output, signal } from '@angular/core';
import { Announcement } from '../../../types/domain/announcement/announcement';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { AnnouncementService } from '../../../api/services/announcement/announcement.service';
import { Message } from 'primeng/message';
import { Button } from 'primeng/button';
import { Textarea } from 'primeng/textarea';
import { MessageService } from 'primeng/api';
import { InputText } from 'primeng/inputtext';
import { DialogComponent } from '../../../shared/components/util/dialog/dialog.component';

interface AnnouncementForm {
  title: FormControl<string>;
  message: FormControl<string>;
}

@Component({
  selector: 'app-announcement-creation-dialog',
  imports: [ReactiveFormsModule, Message, Button, Textarea, InputText, DialogComponent],
  templateUrl: './announcement-creation-dialog.component.html',
  styleUrl: './announcement-creation-dialog.component.css',
})
export class AnnouncementCreationDialogComponent {
  public spaceId = input.required<string>();
  public visible = input<boolean>(false);
  public announcementCreated = output<Announcement>();
  public visibleChange = output<boolean>();
  protected readonly announcementCreationFormSubmitted = signal(false);
  protected readonly announcementCreationForm: FormGroup<AnnouncementForm>;
  protected readonly announcementTitleMaxLength = AnnouncementService.titleMaxLength;
  protected readonly announcementMessageMaxLength = AnnouncementService.messageMaxLength;
  private readonly announcementService = inject(AnnouncementService);
  private readonly fb = inject(FormBuilder);
  private readonly messageService = inject(MessageService);

  constructor() {
    this.announcementCreationForm = this.fb.nonNullable.group({
      title: ['', [Validators.required, Validators.maxLength(this.announcementTitleMaxLength)]],
      message: ['', [Validators.required, Validators.maxLength(this.announcementMessageMaxLength)]],
    });
  }

  protected resetAnnouncementForm(): void {
    this.announcementCreationForm.reset();
    this.announcementCreationFormSubmitted.set(false);
  }

  protected createAnnouncement(): void {
    this.announcementCreationFormSubmitted.set(true);
    if (this.announcementCreationForm.valid) {
      this.announcementService
        .createAnnouncement({
          spaceId: this.spaceId(),
          title: this.announcementCreationForm.controls.title.value,
          message: this.announcementCreationForm.controls.message.value,
        })
        .subscribe(announcement => {
          this.resetAnnouncementForm();
          this.announcementCreated.emit(announcement);
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Announcement created',
          });
        });
    }
  }
}
