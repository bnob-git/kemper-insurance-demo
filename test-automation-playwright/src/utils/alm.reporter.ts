import type {
  FullConfig,
  FullResult,
  Reporter,
  Suite,
  TestCase,
  TestResult,
} from '@playwright/test/reporter';
import axios, { AxiosInstance } from 'axios';

/**
 * ALMReporter - Custom Playwright Reporter that posts test results to the
 * HP ALM (MicroFocus Application Lifecycle Management) REST API.
 *
 * Ported from ALMIntegrationUtils.java. Behaviour:
 *   - Reads ALM credentials/endpoints from process.env (loaded by playwright.config.ts).
 *   - Looks for `alm-id` test annotations to determine the ALM Test Case ID for each test.
 *   - POSTs run results to /qcbin/rest/domains/{domain}/projects/{project}/test-runs.
 *   - Creates defects for failed tests (also stubbed for the demo).
 *
 * Set ALM_API_TOKEN to an empty string to skip ALM publishing entirely. The
 * reporter will log what it would have done without making network calls.
 */

interface AlmRunPayload {
  name: string;
  status: 'Passed' | 'Failed' | 'Blocked' | 'No Run';
  testId: string;
  testSetId?: string | null;
  duration: number;
  executionDate: string;
  comments?: string;
  hostname?: string;
  os?: string;
  testInstance?: string;
}

function pad(n: number, width = 2): string {
  return String(n).padStart(width, '0');
}

function formatAlmDate(date: Date): string {
  return (
    `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ` +
    `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
  );
}

function readAnnotation(test: TestCase, type: string): string | undefined {
  const match = test.annotations.find((a) => a.type === type);
  return match?.description;
}

export default class ALMReporter implements Reporter {
  private readonly baseUrl: string;
  private readonly domain: string;
  private readonly project: string;
  private readonly username: string;
  private readonly token: string;
  private readonly enabled: boolean;
  private readonly client: AxiosInstance;

  private connected = false;

  private passed = 0;
  private failed = 0;
  private skipped = 0;

  constructor() {
    this.baseUrl = process.env.ALM_BASE_URL ?? 'https://alm.kemper.com';
    this.domain = process.env.ALM_DOMAIN ?? 'KEMPER_QA';
    this.project = process.env.ALM_PROJECT ?? 'InsurancePortal';
    this.username = process.env.ALM_USERNAME ?? '';
    this.token = process.env.ALM_API_TOKEN ?? '';
    this.enabled = this.token.length > 0;

    this.client = axios.create({
      baseURL: this.baseUrl,
      timeout: 15_000,
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
        ...(this.token ? { Authorization: `Bearer ${this.token}` } : {}),
      },
    });
  }

  onBegin(_config: FullConfig, suite: Suite): void {
    const totalTests = suite.allTests().length;
    if (!this.enabled) {
      console.info(
        `[ALM] ALM_API_TOKEN not set - reporter is in dry-run mode. Would publish ${totalTests} test runs to ${this.baseUrl}.`,
      );
      return;
    }
    console.info(
      `[ALM] Connecting to ${this.baseUrl} (domain=${this.domain}, project=${this.project}) for ${totalTests} test runs.`,
    );
    this.connected = true;
  }

  async onTestEnd(test: TestCase, result: TestResult): Promise<void> {
    const almId = readAnnotation(test, 'alm-id');
    const testSetId = readAnnotation(test, 'alm-test-set');

    if (result.status === 'passed') this.passed += 1;
    else if (result.status === 'failed' || result.status === 'timedOut') this.failed += 1;
    else this.skipped += 1;

    if (!almId) {
      // Tests without an ALM ID are not reported back. Common for new tests
      // that haven't been mapped to ALM yet.
      return;
    }

    const status = mapStatus(result.status);
    const payload: AlmRunPayload = {
      name: `Auto_Run_${formatAlmDate(new Date())}`,
      status,
      testId: almId,
      testSetId: testSetId ?? null,
      duration: Math.round(result.duration / 1000),
      executionDate: formatAlmDate(new Date()),
      comments: result.error?.message,
    };

    if (!this.enabled) {
      console.info(
        `[ALM dry-run] Would POST run for testId=${almId}, status=${status}, duration=${payload.duration}s`,
      );
      return;
    }

    try {
      await this.postTestRun(payload);
      if (status === 'Failed') {
        await this.createDefect(test, result, almId);
      }
    } catch (err) {
      const msg = err instanceof Error ? err.message : String(err);
      console.warn(`[ALM] Failed to publish run for testId=${almId}: ${msg}`);
    }
  }

  async onEnd(result: FullResult): Promise<void> {
    if (this.connected) {
      console.info(
        `[ALM] Run complete - passed=${this.passed}, failed=${this.failed}, skipped=${this.skipped}, status=${result.status}`,
      );
      this.connected = false;
    }
  }

  private async postTestRun(payload: AlmRunPayload): Promise<void> {
    const url = `/qcbin/rest/domains/${this.domain}/projects/${this.project}/test-runs`;
    await this.client.post(url, {
      name: payload.name,
      status: payload.status,
      'test-id': payload.testId,
      'testcycl-id': payload.testSetId,
      duration: payload.duration,
      'execution-date': payload.executionDate,
      comments: payload.comments,
    });
  }

  private async createDefect(
    test: TestCase,
    result: TestResult,
    almId: string,
  ): Promise<void> {
    const url = `/qcbin/rest/domains/${this.domain}/projects/${this.project}/defects`;
    const summary = `[Automation] Test failed: ${test.title}`;
    const description = [
      `Test: ${test.titlePath().join(' > ')}`,
      `ALM Test ID: ${almId}`,
      `Status: ${result.status}`,
      `Duration: ${Math.round(result.duration / 1000)}s`,
      '',
      'Error:',
      result.error?.stack ?? result.error?.message ?? '(no error message)',
    ].join('\n');

    await this.client.post(url, {
      name: summary,
      description,
      severity: '3-High',
      'detected-by': this.username,
      status: 'New',
      priority: '3-High',
    });
  }
}

function mapStatus(
  playwrightStatus: TestResult['status'],
): AlmRunPayload['status'] {
  switch (playwrightStatus) {
    case 'passed':
      return 'Passed';
    case 'failed':
    case 'timedOut':
    case 'interrupted':
      return 'Failed';
    case 'skipped':
      return 'No Run';
    default:
      return 'Blocked';
  }
}
