import { Component, inject, input, OnInit } from '@angular/core';
import { ResourceSummary } from '../../../shared/model/resource/resource-summary';
import { Page } from '../../../shared/model/page';
import { NgClass } from '@angular/common';
import { PrimeNgResourceIconMapper } from '../../../shared/util/prime-ng-resource-icon-mapper.service';
import { MenuItem, MessageService, PrimeIcons } from 'primeng/api';
import { Button } from 'primeng/button';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { UserCardComponent } from '../../../shared/components/user-card/user-card.component';
import { RelativeTimePipe } from '../../../core/pipes/relative-time.pipe';
import { Panel } from 'primeng/panel';
import { TableModule } from 'primeng/table';
import { ResourcesService } from '../../../core/services/resources/resources.service';
import { DownloadService } from '../../../shared/util/download.service';
import { PrettyBytesPipe } from '../../../core/pipes/pretty-bytes.pipe';
import { Breadcrumb } from 'primeng/breadcrumb';
import { Menu } from 'primeng/menu';

@Component({
  selector: 'app-assignment-resources',
  imports: [
    NgClass,
    Button,
    RouterLink,
    UserCardComponent,
    RelativeTimePipe,
    Panel,
    TableModule,
    PrettyBytesPipe,
    Breadcrumb,
    Menu,
  ],
  templateUrl: './assignment-resources.component.html',
  styleUrl: './assignment-resources.component.css',
})
export class AssignmentResourcesComponent implements OnInit {
  readonly resources = input.required<Page<ResourceSummary>>();
  private readonly route = inject(ActivatedRoute);
  private readonly primeNgResourceIconMapper = inject(PrimeNgResourceIconMapper);
  private readonly resourcesService = inject(ResourcesService);
  private readonly downloadService = inject(DownloadService);
  // TODO remove
  private readonly messageService = inject(MessageService);
  home: MenuItem | undefined;
  pathSegments: MenuItem[] = [];
  contextualMenuItems: MenuItem[] = [];
  assignmentId: string | undefined;

  ngOnInit(): void {
    // FIXME: better way to pass down the assignment identifier...
    this.assignmentId = this.route.snapshot.parent?.parent?.paramMap.get('id') ?? '';
    const segments = this.route.snapshot.url;
    const homeLink = ['/assignments', this.assignmentId, 'resources'];
    this.home = {
      icon: PrimeIcons.HOME,
      routerLink: homeLink,
    };
    for (const segment of segments) {
      this.pathSegments.push({
        label: segment.toString(),
        routerLink: [...homeLink, segment.toString()],
        disabled: segments.at(-1) === segment,
      });
    }
    this.contextualMenuItems = [
      {
        label: 'Add a folder',
        icon: PrimeIcons.FOLDER_PLUS,
        // TODO
        command: e => {
          this.messageService.add({
            severity: 'error',
            summary: 'Not yet implemented',
          });
        },
      },
      {
        label: 'Upload a file',
        icon: PrimeIcons.FILE_ARROW_UP,
        // TODO
        command: e => {
          this.messageService.add({
            severity: 'error',
            summary: 'Not yet implemented',
          });
        },
      },
    ];
  }

  downloadFile(resource: ResourceSummary) {
    this.resourcesService
      .downloadFile(resource.id)
      .subscribe(blob => this.downloadService.triggerDownload(blob, resource.name));
  }

  getIconForResource(resource: ResourceSummary) {
    if (resource.folder) {
      return PrimeIcons.FOLDER;
    } else {
      return this.primeNgResourceIconMapper.getIconForMediaType(resource.mediaType!);
    }
  }
}
