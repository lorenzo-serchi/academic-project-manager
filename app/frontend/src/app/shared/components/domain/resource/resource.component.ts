import { Component, computed, inject, input, Signal } from '@angular/core';
import { FolderType } from '../../../../types/domain/resource/folder-type';
import { MaterialSymbolMapper } from '../../../../util/material-symbol-mapper.service';
import { Resource } from '../../../../types/domain/resource/resource';

export interface UIResource {
  icon?: string;
  iconActive?: string;
  name: string;
  fullPath: string;
  mediaType: string | null;
  nameWithExtension?: string;
  folder: boolean;
  folderType: FolderType | null;
}

@Component({
  selector: 'app-resource',
  imports: [],
  templateUrl: './resource.component.html',
  styleUrl: './resource.component.css',
})
export class ResourceComponent {
  readonly Resource = input.required<Resource | Resource>();
  readonly resource: Signal<UIResource | undefined>;
  readonly type = input<'simple'>('simple');
  readonly size = input<'small' | 'medium' | 'large'>('medium');
  readonly active = input<boolean>();
  readonly showFullPath = input<boolean>(false);
  private readonly primeNgResourceIconMapper = inject(MaterialSymbolMapper);

  constructor() {
    this.resource = computed<UIResource | undefined>(() => {
      const resource = this.Resource();
      if (resource === undefined) return undefined;
      return {
        icon: this.primeNgResourceIconMapper.getIconForResource(
          resource.folder,
          resource.folderType,
          resource.mediaType,
        ),
        iconActive: this.primeNgResourceIconMapper.getActiveIconForResource(
          resource.folder,
          resource.folderType,
          resource.mediaType,
        ),
        name: resource.name,
        fullPath: resource.fullPathWithExtension,
        mediaType: resource.mediaType,
        nameWithExtension: resource.nameWithExtension,
        folder: resource.folder,
        folderType: resource.folderType,
      };
    });
  }
}
