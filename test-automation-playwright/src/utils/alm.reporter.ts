import type {
  Reporter,
  FullConfig,
  Suite,
  TestCase,
  TestResult,
  FullResult,
} from '@playwright/test/reporter';

interface ALMConfig {
  almUrl: string;
  almUsername: string;
  almPassword: string;
  almDomain: string;
  almProject: string;
}

const ALM_DATE_FORMAT: Intl.DateTimeFormatOptions = {
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
  hour: '2-digit',
  minute: '2-digit',
  second: '2-digit',
  hour12: false,
};

class ALMReporter implements Reporter {
  private config: ALMConfig;
  private connected = false;
  private sessionCookie: string | null = null;
  private results: Array<{
    testName: string;
    status: string;
    duration: number;
    error?: string;
  }> = [];

  constructor() {
    this.config = {
      almUrl: process.env.ALM_URL || 'https://alm.kemper.com',
      almUsername: process.env.ALM_USERNAME || 'automation_user',
      almPassword: process.env.ALM_PASSWORD || '',
      almDomain: process.env.ALM_DOMAIN || 'KEMPER_QA',
      almProject: process.env.ALM_PROJECT || 'InsurancePortal',
    };
  }

  onBegin(_config: FullConfig, _suite: Suite): void {
    this.connect();
    console.log('[ALM Reporter] Test run started');
  }

  onTestEnd(test: TestCase, result: TestResult): void {
    const almStatus = this.mapPlaywrightStatusToALM(result.status);
    const duration = result.duration / 1000;

    this.results.push({
      testName: test.title,
      status: almStatus,
      duration,
      error: result.error?.message,
    });

    this.reportTestRunResult(
      test.parent?.title || 'Default',
      test.title,
      almStatus,
      duration,
      result.error?.message
    );
  }

  async onEnd(result: FullResult): Promise<void> {
    console.log(
      `[ALM Reporter] Test run finished: ${result.status}. Total: ${this.results.length} tests`
    );

    const passed = this.results.filter((r) => r.status === 'Passed').length;
    const failed = this.results.filter((r) => r.status === 'Failed').length;
    const blocked = this.results.filter((r) => r.status === 'Blocked').length;

    console.log(`[ALM Reporter] Results: ${passed} passed, ${failed} failed, ${blocked} blocked`);

    for (const failedResult of this.results.filter((r) => r.status === 'Failed')) {
      this.createDefect(
        failedResult.testName,
        `[AUTO] ${failedResult.testName} failed`,
        failedResult.error || 'No error details',
        '3-High',
        this.config.almUsername
      );
    }

    this.disconnect();
  }

  // Authentication (stubbed)
  private connect(): boolean {
    console.log(
      `[ALM STUB] POST ${this.config.almUrl}/qcbin/authentication-point/authenticate`
    );
    this.sessionCookie = `ALM_USER=stub_session_${Date.now()}`;
    this.connected = true;
    console.log('[ALM STUB] Authentication successful. Session established.');
    return true;
  }

  private disconnect(): void {
    if (this.connected) {
      console.log('[ALM STUB] POST /qcbin/authentication-point/logout');
      this.sessionCookie = null;
      this.connected = false;
      console.log('[ALM STUB] ALM session ended.');
    }
  }

  // Test run reporting (stubbed)
  private reportTestRunResult(
    testSetId: string,
    testCaseId: string,
    status: string,
    duration: number,
    comments?: string
  ): string | null {
    if (!this.connected) {
      console.warn(`[ALM] Not connected - skipping test run report for: ${testCaseId}`);
      return null;
    }

    const now = new Date();
    const runEntity = {
      name: `Auto_Run_${now.toLocaleString('en-US', ALM_DATE_FORMAT)}`,
      status,
      'test-id': testCaseId,
      'testcycl-id': testSetId,
      duration,
      comments: comments || '',
      'exec-date': now.toISOString().split('T')[0],
      'exec-time': now.toTimeString().split(' ')[0],
      owner: this.config.almUsername,
      'subtype-id': 'hp.qc.run.MANUAL',
    };

    const stubRunId = `RUN-${Date.now()}`;
    console.log(
      `[ALM STUB] POST ${this.buildApiUrl('test-runs')} -> Created Run ID: ${stubRunId}`
    );
    console.log(`[ALM STUB] Run entity: ${JSON.stringify(runEntity)}`);
    return stubRunId;
  }

  // Defect management (stubbed)
  private createDefect(
    testName: string,
    summary: string,
    description: string,
    severity: string,
    assignedTo: string
  ): string | null {
    if (!this.connected) {
      console.warn(`[ALM] Not connected - cannot create defect for: ${testName}`);
      return null;
    }

    const defectEntity = {
      name: `[AUTO] ${summary}`,
      description,
      severity,
      status: 'New',
      'detected-by': this.config.almUsername,
      'assigned-to': assignedTo,
      priority: '2-Medium',
      'detected-in-release': '2024.Q1',
      'user-template-03': 'Automation',
      'user-template-04': testName,
    };

    const stubDefectId = `DEF-${10000 + Math.floor(Math.random() * 89999)}`;
    console.log(
      `[ALM STUB] POST ${this.buildApiUrl('defects')} -> Created Defect ID: ${stubDefectId}`
    );
    console.log(`[ALM STUB] Defect entity: ${JSON.stringify(defectEntity)}`);
    return stubDefectId;
  }

  private buildApiUrl(resource: string): string {
    return `${this.config.almUrl}/qcbin/rest/domains/${this.config.almDomain}/projects/${this.config.almProject}/${resource}`;
  }

  private mapPlaywrightStatusToALM(
    status: 'passed' | 'failed' | 'timedOut' | 'skipped' | 'interrupted'
  ): string {
    switch (status) {
      case 'passed':
        return 'Passed';
      case 'failed':
      case 'timedOut':
        return 'Failed';
      case 'skipped':
      case 'interrupted':
        return 'Blocked';
      default:
        return 'Not Completed';
    }
  }
}

export default ALMReporter;
