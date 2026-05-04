/**
 * Cucumber.js configuration for the Kemper Insurance BDD suite.
 *
 * Run with: npm run test:bdd
 */
import * as dotenv from 'dotenv';
import * as path from 'path';

const envFile = process.env.TEST_ENV ? `.env.${process.env.TEST_ENV}` : '.env';
dotenv.config({ path: path.resolve(__dirname, envFile) });

const config = {
  default: {
    paths: ['src/features/**/*.feature'],
    import: ['src/step-definitions/**/*.ts'],
    requireModule: ['ts-node/register'],
    format: [
      'progress-bar',
      'html:reports/cucumber/cucumber-report.html',
      'json:reports/cucumber/cucumber-report.json',
    ],
    formatOptions: {
      snippetInterface: 'async-await',
    },
    timeout: 60_000,
  },
};

export default config;
