import { inject, Injectable } from '@angular/core';
import { Label } from '../../../types/domain/label/label';
import { Router } from '@angular/router';
import { Space } from '../../../types/domain/space/space';

@Injectable({
  providedIn: 'root',
})
export class LabelsNavigatorService {
  private readonly router = inject(Router);

  navigateHome(space: Space | null): Promise<void> {
    if (space === null) {
      console.warn('Space is not set');
      return Promise.resolve();
    } else {
      return this._navigateToLabel(space.id, null);
    }
  }

  navigateToLabel(label: Label, space: Space | null): Promise<void> {
    if (space === null) {
      console.warn('Space is not set');
      return Promise.resolve();
    } else {
      return this._navigateToLabel(space.id, label.name);
    }
  }

  private async _navigateToLabel(spaceId: string, name: string | null): Promise<void> {
    const urlPath = this.toUrlPath(spaceId, name);
    await this.router.navigate(urlPath);
  }

  private toUrlPath(spaceId: string, name: string | null) {
    return name === null ? ['/spaces', spaceId, 'labels'] : ['/spaces', spaceId, 'labels', name];
  }
}
