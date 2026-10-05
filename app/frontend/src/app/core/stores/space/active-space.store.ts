import { inject, Injectable, signal } from '@angular/core';
import { Space } from '../../../types/domain/space/space';
import { SpaceService } from '../../../api/services/space/space.service';
import { SpaceFetchOptionalField } from '../../../api/services/space/query/space-optional-field';
import { mergeDefined } from '../../../util/type-utils';

@Injectable({
  providedIn: 'root',
})
export class ActiveSpaceStore {
  private readonly spaceService = inject(SpaceService);
  private readonly _space = signal<Space | null>(null);
  readonly space = this._space.asReadonly();

  set(space: Space | null): void {
    if (this._space() === null) {
      this._space.set(space);
    } else {
      this._space.update(currSpace => mergeDefined(currSpace, space));
    }
  }

  refetchFields(fieldsToInclude?: SpaceFetchOptionalField[]): void {
    const spaceId = this._space()?.id;
    if (spaceId === undefined) {
      throw new Error('Space not set.');
    }
    this.spaceService
      .getSpace({
        id: spaceId,
        fetchOptions: {
          fieldsToInclude: fieldsToInclude,
        },
      })
      .subscribe(space => this._space.update(currSpace => mergeDefined(currSpace, space)));
  }

  requireFields(fieldsToInclude?: SpaceFetchOptionalField[]): void {
    const spaceId = this._space()?.id;
    if (spaceId === undefined) {
      throw new Error('Space not set.');
    }
    this.spaceService
      .getSpace({
        id: spaceId,
        fetchOptions: {
          // FIXME [performance] do not re-fetch the field if already present (?). Requires an
          //  cache eviction policy.
          fieldsToInclude: fieldsToInclude,
        },
      })
      .subscribe(space => this._space.update(currSpace => mergeDefined(currSpace, space)));
  }
}
