import { test, expect } from '@playwright/test';
import { LoginPage } from '../../src/pages/LoginPage';
import { ClaimSubmitPage } from '../../src/pages/ClaimSubmitPage';
import { NavigationBar } from '../../src/components/NavigationBar';
import { getTomorrow } from '../../src/utils/date.util';

test.describe('Claim Submission @claim @claim-submission @regression', () => {
  let claimPage: ClaimSubmitPage;

  test.beforeEach(async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    claimPage = new ClaimSubmitPage(page);
    await claimPage.goto();
  });

  test('Agent successfully submits a new auto collision claim @smoke @auto-claim', async () => {
    await claimPage.selectPolicyNumber('POL-AUTO-20240115-001');
    await claimPage.selectClaimType('Auto');
    await claimPage.selectClaimSubType('Collision');
    await claimPage.fillClaimantDetails({
      name: 'Michael Chen',
      phone: '773-555-0202',
      email: 'michael.chen@gmail.com',
    });
    await claimPage.clickStep1Next();

    await claimPage.fillIncidentDetails({
      dateOfLoss: '01/28/2024',
      timeOfLoss: '14:35',
      location: 'Michigan Ave & E Wacker Dr, Chicago, IL 60601',
      description:
        'Vehicle rear-ended at a stoplight. Damage to bumper and trunk.',
      estimatedDamage: '4500',
    });
    await claimPage.clickStep2Next();

    await claimPage.clickStep3Next();

    await claimPage.reviewAndSubmit();

    await claimPage.assertSubmissionSuccess();
    await claimPage.assertClaimNumberGenerated();
  });

  test('Agent successfully submits a new home water damage claim @home-claim', async () => {
    await claimPage.selectPolicyNumber('POL-HOME-20231001-042');
    await claimPage.selectClaimType('Home');
    await claimPage.selectClaimSubType('Water Damage');
    await claimPage.fillClaimantDetails({
      name: 'Patricia Nguyen',
      phone: '312-555-0303',
      email: 'patricia.nguyen@email.com',
    });
    await claimPage.clickStep1Next();

    await claimPage.fillIncidentDetails({
      dateOfLoss: '12/15/2023',
      timeOfLoss: '02:00',
      location: '1822 W Belmont Ave, Chicago, IL 60657',
      description:
        'Burst pipe in second floor bathroom. Water damage to ceiling and walls.',
      estimatedDamage: '18500',
    });
    await claimPage.clickStep2Next();

    await claimPage.clickStep3Next();

    await claimPage.reviewAndSubmit();

    await claimPage.assertSubmissionSuccess();
    await claimPage.assertClaimNumberGenerated();
  });

  test('Claim form displays validation errors when required Step 1 fields are empty @validation', async () => {
    await claimPage.clickStep1Next();
    await claimPage.assertRequiredFieldError();
  });

  test('System prevents claim submission when date of loss is in the future @validation @date-validation', async () => {
    await claimPage.selectPolicyNumber('POL-AUTO-20240115-001');
    await claimPage.selectClaimType('Auto');
    await claimPage.selectClaimSubType('Collision');
    await claimPage.fillClaimantDetails({
      name: 'Michael Chen',
      phone: '773-555-0202',
      email: 'michael.chen@gmail.com',
    });
    await claimPage.clickStep1Next();

    await claimPage.fillDateOfLoss(getTomorrow());
    await claimPage.clickStep2Next();

    await claimPage.assertFutureDateError();
  });

  test('Agent attaches a supporting document to a claim @document-upload', async () => {
    await claimPage.selectPolicyNumber('POL-AUTO-20240115-001');
    await claimPage.selectClaimType('Auto');
    await claimPage.selectClaimSubType('Collision');
    await claimPage.fillClaimantDetails({
      name: 'Michael Chen',
      phone: '773-555-0202',
      email: 'michael.chen@gmail.com',
    });
    await claimPage.clickStep1Next();

    await claimPage.fillIncidentDetails({
      dateOfLoss: '01/28/2024',
      timeOfLoss: '10:00',
      location: 'Chicago, IL',
      description: 'Vehicle damage from parking lot.',
      estimatedDamage: '1500',
    });
    await claimPage.clickStep2Next();

    await claimPage.uploadSupportingDocument(
      'testdata/sample-document.pdf',
      'Photo Evidence',
      'Damage photo'
    );

    await claimPage.assertDocumentUploaded();
  });

  test('Submitted claim receives a system-generated claim number in the correct format @claim-number', async () => {
    await claimPage.selectPolicyNumber('POL-AUTO-20240115-001');
    await claimPage.selectClaimType('Auto');
    await claimPage.selectClaimSubType('Comprehensive');
    await claimPage.fillClaimantDetails({
      name: 'Michael Chen',
      phone: '773-555-0202',
      email: 'michael.chen@gmail.com',
    });
    await claimPage.clickStep1Next();

    await claimPage.fillIncidentDetails({
      dateOfLoss: '02/10/2024',
      timeOfLoss: '08:00',
      location: 'Grant Park, Chicago, IL 60601',
      description: 'Hailstorm damaged vehicle roof and hood.',
      estimatedDamage: '3200',
    });
    await claimPage.clickStep2Next();

    await claimPage.clickStep3Next();

    await claimPage.reviewAndSubmit();

    await claimPage.assertSubmissionSuccess();
    await claimPage.assertClaimNumberGenerated();
  });

  test('Agent cannot skip wizard steps without completing prior steps @validation @wizard', async () => {
    await claimPage.selectPolicyNumber('POL-AUTO-20240115-001');
    await claimPage.selectClaimType('Auto');
    await claimPage.selectClaimSubType('Collision');

    await claimPage.clickStep3Next();

    await claimPage.assertOnStep(1);
    await claimPage.assertFormValidationSummary();
  });

  test('System rejects claim when date of loss is before policy effective date @validation @date-validation', async () => {
    await claimPage.selectPolicyNumber('POL-AUTO-20240115-001');
    await claimPage.selectClaimType('Auto');
    await claimPage.selectClaimSubType('Collision');
    await claimPage.fillClaimantDetails({
      name: 'Michael Chen',
      phone: '773-555-0202',
      email: 'michael.chen@gmail.com',
    });
    await claimPage.clickStep1Next();

    await claimPage.fillDateOfLoss('01/01/2020');
    await claimPage.clickStep2Next();

    await expect(
      claimPage.page.locator("[data-testid='date-outside-policy-error']")
    ).toBeVisible();
  });

  test('System rejects unsupported file format during document upload @document-upload @negative', async () => {
    await claimPage.selectPolicyNumber('POL-AUTO-20240115-001');
    await claimPage.selectClaimType('Auto');
    await claimPage.selectClaimSubType('Collision');
    await claimPage.fillClaimantDetails({
      name: 'Michael Chen',
      phone: '773-555-0202',
      email: 'michael.chen@gmail.com',
    });
    await claimPage.clickStep1Next();

    await claimPage.fillIncidentDetails({
      dateOfLoss: '01/28/2024',
      timeOfLoss: '10:00',
      location: 'Chicago, IL',
      description: 'Vehicle damage.',
      estimatedDamage: '2000',
    });
    await claimPage.clickStep2Next();

    await claimPage.uploadSupportingDocument(
      'testdata/malicious.exe',
      'Other',
      'Test upload'
    );

    await expect(
      claimPage.page.locator("[data-testid='unsupported-file-format-error']")
    ).toBeVisible();
  });
});
