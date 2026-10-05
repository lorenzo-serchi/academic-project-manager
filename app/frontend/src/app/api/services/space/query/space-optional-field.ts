/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Space } from '../../../../types/domain/space/space';
import { SpaceCapabilities } from '../../../../types/domain/space/space-capabilities';
import { OptionalKeys, SuffixKey } from '../../../../util/type-utils';
import { SpaceStatistics } from '../../../../types/domain/space-statistics/space-statistics';

export type SpaceFetchOptionalField = Exclude<
  | OptionalKeys<Space>
  | SuffixKey<keyof SpaceCapabilities, '_capability'>
  | SuffixKey<keyof SpaceStatistics, '_statistics'>,
  'statistics' | 'capabilities'
>;

export type SpaceListOptionalField = Exclude<
  OptionalKeys<Space> | SuffixKey<keyof SpaceStatistics, '_statistics'>,
  'statistics' | 'capabilities'
>;
