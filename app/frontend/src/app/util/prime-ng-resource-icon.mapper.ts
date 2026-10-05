import { Injectable } from '@angular/core';
import { PrimeIcons } from 'primeng/api';
import { FolderType } from '../types/domain/resource/folder-type';

@Injectable({
  providedIn: 'root',
})
export class PrimeNgResourceIconMapper {
  private readonly mediaTypeIconMap: Record<string, string> = {
    'application/pdf': PrimeIcons.FILE_PDF,
    'application/msword': PrimeIcons.FILE_WORD,
    'application/vnd.ms-excel': PrimeIcons.FILE_EXCEL,
    'image/png': PrimeIcons.IMAGE,
    'image/jpeg': PrimeIcons.IMAGE,
    'image/gif': PrimeIcons.IMAGE,
    'text/plain': PrimeIcons.FILE,
    'text/csv': PrimeIcons.FILE,
    // FIXME [maintainability] find an existing library that does this mapping
  };

  getIconForResource(folder: boolean, folderType?: FolderType, mediaType?: string): string {
    if (folder) {
      switch (folderType) {
        case FolderType.Home:
          return PrimeIcons.HOME;
        case FolderType.Trash:
          return PrimeIcons.TRASH;
        default:
          return PrimeIcons.FOLDER;
      }
    }
    if (mediaType !== undefined) {
      // exact match
      if (this.mediaTypeIconMap[mediaType]) return this.mediaTypeIconMap[mediaType];

      // group match like image/* or application/*
      const type = mediaType.split('/')[0];
      const groupKey = `${type}/*`;
      if (this.mediaTypeIconMap[groupKey]) return this.mediaTypeIconMap[groupKey];
    }
    return PrimeIcons.FILE;
  }
}
