import { Injectable } from '@angular/core';
import { FolderType } from '../types/domain/resource/folder-type';
import { MaterialSymbol } from '../types/material-symbol';

@Injectable({
  providedIn: 'root',
})
export class MaterialSymbolMapper {
  private readonly mediaTypeIconMap: Record<string, string> = {
    'application/pdf': MaterialSymbol.PictureAsPdf,
    'application/json': MaterialSymbol.FileJson,
    'application/xml': MaterialSymbol.CodeXml,
    'application/zip': MaterialSymbol.FolderZip,
    'application/gzip': MaterialSymbol.FolderZip,
    'application/x-tar': MaterialSymbol.FolderZip,
    'application/x-7z-compressed': MaterialSymbol.FolderZip,
    'application/vnd-rar': MaterialSymbol.FolderZip,
    'application/x-xz': MaterialSymbol.FolderZip,
    'application/yaml': MaterialSymbol.TextSnippet,
    'audio/*': MaterialSymbol.AudioFile,
    'image/gif': MaterialSymbol.GifBox,
    'image/*': MaterialSymbol.Image,
    'text/csv': MaterialSymbol.Csv,
    'text/html': MaterialSymbol.Html,
    'text/css': MaterialSymbol.Css,
    'text/*': MaterialSymbol.TextSnippet,
    'video/*': MaterialSymbol.VideoFile,
    // TODO [feature] add more file types
  };

  getIconForResource(
    folder: boolean,
    folderType: FolderType | null,
    mediaType: string | null,
  ): string {
    if (folder) {
      switch (folderType) {
        case FolderType.Home:
          return MaterialSymbol.Home;
        case FolderType.Trash:
          return MaterialSymbol.Delete;
        case FolderType.Archive:
          return MaterialSymbol.HomeStorage;
        default:
          return MaterialSymbol.Folder;
      }
    }
    if (mediaType !== null) {
      // exact match
      if (this.mediaTypeIconMap[mediaType]) {
        return this.mediaTypeIconMap[mediaType];
      }

      // group match like image/* or application/*
      const type = mediaType.split('/')[0];
      const groupKey = `${type}/*`;
      if (this.mediaTypeIconMap[groupKey]) {
        return this.mediaTypeIconMap[groupKey];
      }
    }
    return MaterialSymbol.Draft;
  }

  getActiveIconForResource(
    folder: boolean,
    folderType: FolderType | null,
    mediaType: string | null,
  ): string {
    if (folder) {
      switch (folderType) {
        case FolderType.Home:
          return MaterialSymbol.Home;
        case FolderType.Trash:
          return MaterialSymbol.Delete;
        case FolderType.Archive:
          return MaterialSymbol.HomeStorage;
        default:
          return MaterialSymbol.FolderOpen;
      }
    } else {
      return this.getIconForResource(folder, folderType, mediaType);
    }
  }
}
