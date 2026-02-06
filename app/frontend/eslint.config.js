/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

// @ts-check
const eslint = require('@eslint/js');
const { defineConfig } = require('eslint/config');
const tseslint = require('typescript-eslint');
const angular = require('angular-eslint');
const typescriptParser = require('@typescript-eslint/parser');
const typescriptEslintPlugin = require('@typescript-eslint/eslint-plugin');
const boundaries = require('eslint-plugin-boundaries');

module.exports = defineConfig([
  {
    files: ['**/*.ts'],
    ignores: ['src/app/core/api/**'],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.recommended,
      tseslint.configs.stylistic,
      angular.configs.tsRecommended,
    ],
    processor: angular.processInlineTemplates,
    languageOptions: { parser: typescriptParser },
    plugins: {
      typescriptEslintPlugin,
      boundaries,
    },
    settings: {
      'import/resolver': {
        typescript: {
          alwaysTryTypes: true,
        },
      },
      'boundaries/elements': [
        { type: 'generated-api', pattern: 'src/app/core/api/generated/**' },
        { type: 'core-services', pattern: 'src/app/core/services/**' },
        { type: 'core-api-mappers', pattern: 'src/app/core/api/mappers/**' },
        { type: 'core-mappers', pattern: 'src/app/core/mappers/**' },
        { type: 'shared-components', pattern: 'src/app/shared/components/**' },
        { type: 'shared-models', pattern: 'src/app/shared/models/**' },
        { type: 'features', pattern: 'src/app/features/**' },
      ],
    },
    rules: {
      '@angular-eslint/directive-selector': [
        'error',
        {
          type: 'attribute',
          prefix: 'app',
          style: 'camelCase',
        },
      ],
      '@angular-eslint/component-selector': [
        'error',
        {
          type: 'element',
          prefix: 'app',
          style: 'kebab-case',
        },
      ],
      'boundaries/element-types': [
        2,
        {
          default: 'disallow',
          rules: [
            {
              from: 'shared-components',
              allow: ['shared-models', 'core-services'],
            },
            {
              from: 'core-services',
              allow: ['shared-models', 'core-api-mappers', 'generated-api'],
            },
            {
              from: 'core-api-mappers',
              allow: ['shared-models', 'generated-api'],
            },
            { from: 'shared-models', disallow: ['*'] },
            {
              from: 'features',
              allow: ['shared-components', 'shared-models', 'core-services', 'core-mappers'],
            },
          ],
        },
      ],
    },
  },
  {
    files: ['**/*.html'],
    extends: [angular.configs.templateRecommended, angular.configs.templateAccessibility],
    rules: {
      '@angular-eslint/template/attributes-order': ['error'],
    },
  },
]);
