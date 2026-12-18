/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { effect, inject, Injectable, signal, Signal } from '@angular/core';
import { Label } from '../../../types/domain/label/label';
import { arraysAreEqual } from '../../../util/array-utils';
import { EMPTY, map, Observable, of, Subject, tap } from 'rxjs';
import { emptyPage, Page } from '../../../types/page';
import { Space } from '../../../types/domain/space/space';
import { LabelService } from '../../../api/services/label/label.service';
import { LabelSortRule } from '../../../api/services/label/query/label-sort-rule';
import { LabelCapabilities } from '../../../types/domain/label/label-capabilities';
import { LabelListOptionalField } from '../../../api/services/label/query/label-list-optional-field';
import { LabelListQuery } from '../../../api/services/label/query/label-list-query';
import { LabelFetchOptionalField } from '../../../api/services/label/query/label-fetch-optional-field';

interface CachedLabel {
  label: Label;
  loadedAt: Date;
}

@Injectable({
  providedIn: 'root',
})
export class SpaceLabelsStore {
  private readonly labelService = inject(LabelService);
  private readonly cache = new Map<string, CachedLabel>();
  private readonly _selectedLabel = signal<Label | null>(null);
  readonly selectedLabel = this._selectedLabel.asReadonly();

  private sortRules: Signal<LabelSortRule[]> = signal([]);
  private space: Signal<Space | null> = signal(null);

  constructor() {
    effect(() => {
      this.sortRules();
      this.space();
      this.cache.clear();
    });
  }

  public initialize(
    sortRules: Signal<LabelSortRule[]>,
    space: Signal<Space | null>,
    labelCreated: Subject<Label>,
    labelMoved: Subject<{ oldLabel: Label; newLabel: Label }>,
    labelDeleted: Subject<Label>,
  ): void {
    if (!arraysAreEqual(this.sortRules(), sortRules())) {
      for (const cached of this.cache.values()) {
        cached.label.children = undefined;
      }
    }
    this.sortRules = sortRules;
    this.space = space;
    labelCreated.subscribe(this.refreshCache);
    labelMoved.subscribe(({ oldLabel, newLabel }: { oldLabel: Label; newLabel: Label }) => {
      this.removeLabel(oldLabel);
      this.refreshCache(newLabel);
    });
    labelDeleted.subscribe(this.removeLabel);
  }

  public setSelectedLabel(selectedLabel: Label | null): void {
    this._selectedLabel.set(selectedLabel);
  }

  public list(cursor: string, parentId: string): Observable<Page<Label>> {
    const spaceId = this.space()?.id;
    if (spaceId) {
      return this.labelService
        .listLabels({
          spaceId: spaceId,
          parentLabelId: parentId,
          sortRules: this.sortRules(),
          cursor: cursor,
        })
        .pipe(
          tap(resourcesPage => {
            this.refreshCache(resourcesPage.items);
            return resourcesPage;
          }),
        );
    } else {
      console.warn('Space is not set');
      return of(emptyPage());
    }
  }

  public getCapabilitiesFor(id: string): Observable<LabelCapabilities | undefined> {
    const cached = this.cache.get(id);
    if (cached === undefined) {
      return this.fetch(id).pipe(map(resource => resource?.capabilities));
    } else if (cached.label.capabilities === undefined) {
      return this.labelService.getCapabilities(id).pipe(
        tap(capabilities => {
          cached.label.capabilities = capabilities;
          if (cached.label.id === this._selectedLabel()?.id) {
            this._selectedLabel.set(cached.label);
          }
        }),
      );
    } else {
      return of(cached.label.capabilities);
    }
  }

  public getRootLabels(fieldsToInclude?: LabelListOptionalField[]) {
    const spaceId = this.space()?.id;
    if (spaceId) {
      return this.labelService.listLabels({
        spaceId: spaceId,
        hasParent: false,
        sortRules: this.sortRules(),
        fieldsToInclude: fieldsToInclude,
      });
    } else {
      console.warn('Space is not set');
      return EMPTY;
    }
  }

  public getByName(name: string, fieldsToInclude?: LabelListOptionalField[]) {
    const cachedResource = [...this.cache.values()].find(cl => cl.label.name === name);
    if (cachedResource === undefined) {
      return this.fetchByName(name, fieldsToInclude);
    } else {
      return of(cachedResource.label);
    }
  }

  public get(
    id: string,
    fieldsToInclude?: LabelFetchOptionalField[],
    invalidateCache = false,
  ): Observable<Label | undefined> {
    if (invalidateCache) {
      return this.fetch(id, fieldsToInclude);
    } else {
      const cached = this.cache.get(id);
      if (cached === undefined) {
        return this.fetch(id, fieldsToInclude);
      } else if (cached.label.children === undefined) {
        const label = cached.label;
        const spaceId = this.space()?.id;
        if (spaceId) {
          const loadChildrenQuery: LabelListQuery = {
            spaceId: spaceId,
            sortRules: this.sortRules(),
            parentLabelId: label.id,
            fieldsToInclude: [LabelListOptionalField.Children],
          };
          return this.labelService.listLabels(loadChildrenQuery).pipe(
            map(labelsPage => {
              label.children = labelsPage;
              this.refreshCache(labelsPage.items);
              return label;
            }),
          );
        } else {
          console.warn('Space is not set');
          return EMPTY;
        }
      } else {
        return of(cached.label);
      }
    }
  }

  public set(labels: Label[] | Label): void {
    this.refreshCache(labels);
  }

  private fetchByName(
    name: string,
    fieldsToInclude?: LabelListOptionalField[],
  ): Observable<Label | undefined> {
    const spaceId = this.space()?.id;
    if (spaceId) {
      return this.labelService
        .listLabels({
          spaceId: spaceId,
          name: name,
          sortRules: this.sortRules(),
          fieldsToInclude: fieldsToInclude,
        })
        .pipe(
          map(page => page.items.at(0)),
          tap(label => {
            if (label !== undefined) {
              // FIXME [refactor] just put all this inside refreshCache (and pass include)
              // FIXME [concurrency] this is a critical section
              this.cache.set(label.id, { label: label, loadedAt: new Date() });
              if (label.children !== undefined) {
                this.refreshCache(label.children.items);
              }
              if (label.ancestors !== undefined) {
                this.refreshCache(label.ancestors.items);
              }
              if (label.id === this._selectedLabel()?.id) {
                this._selectedLabel.set(label);
              }
            }
          }),
        );
    } else {
      console.warn('Space is not set');
      return EMPTY;
    }
  }

  private fetch(
    id: string,
    fieldsToInclude?: LabelFetchOptionalField[],
  ): Observable<Label | undefined> {
    return this.labelService
      .getLabel({
        id: id,
        fetchOptions: {
          // FIXME [performance] set limit....
          fieldsToInclude: fieldsToInclude,
          childrenSortRules: this.sortRules(),
        },
      })
      .pipe(
        tap(label => {
          // FIXME [concurrency] this is a critical section
          this.cache.set(label.id, { label: label, loadedAt: new Date() });
          if (label.id === this._selectedLabel()?.id) {
            this._selectedLabel.set(label);
          }
        }),
      );
  }

  // FIXME [concurrency] this is a critical section
  private removeLabel(label: Label) {
    const stack = [label];
    const descendants = [label];
    while (stack.length > 0) {
      const l = stack.pop();
      if (l?.children !== undefined) {
        descendants.push(...l.children.items);
        stack.push(...l.children.items);
      }
    }
    for (const descendant of descendants) {
      // FIXME [concurrency] this is a critical section
      this.cache.delete(descendant.id);
    }
  }

  // FIXME [concurrency] this is a critical section
  private refreshCache(labels: Label[] | Label) {
    labels = Array.isArray(labels) ? labels : [labels];
    const now = new Date();
    labels
      .flatMap(r => [r, ...(r.children?.items ?? []), ...(r.ancestors?.items ?? [])])
      .forEach(l => {
        // FIXME [concurrency] this is a critical section
        this.cache.set(l.id, {
          label: l,
          loadedAt: now,
        });
        if (l.id === this._selectedLabel()?.id) {
          this._selectedLabel.set(l);
        }
      });
  }
}
