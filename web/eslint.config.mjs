import eslint from '@eslint/js';
import angular from 'angular-eslint';
import { defineConfig, globalIgnores } from 'eslint/config';
import tseslint from 'typescript-eslint';

const importFrom = (...names) => ({
  patterns: names.map((name) => ({
    regex: `(^|/)${name}(/|$)`,
    message: 'Micro frontends and the shell must not import from each other. Use @tool-vault/shared.',
  })),
});

export default defineConfig([
  globalIgnores(['dist/', '.angular/']),
  {
    files: ['**/*.ts'],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.strict,
      tseslint.configs.stylistic,
      angular.configs.tsRecommended,
    ],
    processor: angular.processInlineTemplates,
    rules: {
      '@typescript-eslint/no-unused-vars': ['error', { argsIgnorePattern: '^_' }],
      '@typescript-eslint/no-extraneous-class': ['error', { allowWithDecorator: true }],
      '@typescript-eslint/no-empty-function': ['error', { allow: ['arrowFunctions'] }],
    },
  },
  {
    files: ['**/*.html'],
    extends: [angular.configs.templateRecommended, angular.configs.templateAccessibility],
  },
  { files: ['shell/**/*.ts'], rules: { 'no-restricted-imports': ['error', importFrom('inventory')] } },
  { files: ['inventory/**/*.ts'], rules: { 'no-restricted-imports': ['error', importFrom('shell')] } },
  { files: ['shared/**/*.ts'], rules: { 'no-restricted-imports': ['error', importFrom('shell', 'inventory')] } },
]);
