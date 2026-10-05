/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { RequestSortRule } from './request-sort-rule';
import { RequestStatus } from '../../../../types/domain/request/request-status';
import { RequestType } from '../../../../types/domain/request/request-type';
import { ListQuery } from '../../../../types/list-query';

export interface RequestListQuery extends ListQuery {
  requesterNameContains?: string;
  spaceIdIn?: string[];
  targetTeamId?: string;
  targetTaskId?: string;
  userIsReviewer?: boolean;
  userIsRequester?: boolean;
  createdBefore?: Date;
  createdAfter?: Date;
  typeIn?: RequestType[];
  status?: RequestStatus;
  reviewed?: boolean;
  sort?: RequestSortRule[];
}
