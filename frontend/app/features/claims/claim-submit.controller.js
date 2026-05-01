/**
 * Claim Submit Controller
 *
 * Handles the claim submission form.
 * This is probably the most complex controller and has the most anti-patterns:
 * - Heavy $scope usage
 * - Direct DOM manipulation with jQuery
 * - Deep watches
 * - Mixed validation approaches
 * - Direct $http mixed with service calls
 *
 * @author dchen
 * @date 2017-01-20
 * Updated: 2018-03-20 - added multi-step form
 */

'use strict';

angular.module('kemperInsurance')
    .controller('ClaimSubmitController', [
        '$scope',
        '$rootScope',
        '$state',
        '$timeout',
        '$http',
        'PolicyService',
        'ClaimService',
        'NotificationService',
        'APP_CONFIG',
        'EVENTS',
        function($scope, $rootScope, $state, $timeout, $http, PolicyService, ClaimService, NotificationService, APP_CONFIG, EVENTS) {

            // Form steps
            $scope.currentStep = 1;
            $scope.totalSteps = 3;
            $scope.isSubmitting = false;
            $scope.submitSuccess = false;
            $scope.submittedClaim = null;

            // Available policies for dropdown
            $scope.availablePolicies = [];
            $scope.isLoadingPolicies = true;

            // Form model
            $scope.claimForm = {
                policyNumber: '',
                policyType: '',
                claimantName: '',
                dateOfLoss: '',
                description: '',
                location: '',
                estimatedAmount: '',
                injuriesReported: false,
                policeReportFiled: false,
                policeReportNumber: '',
                contactPhone: '',
                contactEmail: '',
                preferredContact: 'email',
                additionalNotes: ''
            };

            // Validation state
            $scope.validationErrors = {};

            /**
             * Load available policies for the dropdown
             */
            function loadPolicies() {
                $scope.isLoadingPolicies = true;

                PolicyService.getAllPolicies()
                    .then(function(policies) {
                        // Only show active policies
                        $scope.availablePolicies = policies.filter(function(p) {
                            return p.status === 'Active';
                        });

                        // Pre-fill claimant name from current user
                        if ($rootScope.currentUser) {
                            $scope.claimForm.claimantName = $rootScope.currentUser.firstName + ' ' + $rootScope.currentUser.lastName;
                            $scope.claimForm.contactEmail = $rootScope.currentUser.email || '';
                            $scope.claimForm.contactPhone = $rootScope.currentUser.phone || '';
                        }
                    })
                    .catch(function(error) {
                        NotificationService.error('Failed to load policies.');
                        console.error('[ClaimSubmitController] Error loading policies:', error);
                    })
                    .finally(function() {
                        $scope.isLoadingPolicies = false;
                    });
            }

            /**
             * When policy is selected, auto-fill policy type
             */
            $scope.onPolicySelected = function() {
                var selectedPolicy = null;
                for (var i = 0; i < $scope.availablePolicies.length; i++) {
                    if ($scope.availablePolicies[i].policyNumber === $scope.claimForm.policyNumber) {
                        selectedPolicy = $scope.availablePolicies[i];
                        break;
                    }
                }

                if (selectedPolicy) {
                    $scope.claimForm.policyType = selectedPolicy.coverageType;
                    // Auto-fill location for home/commercial policies
                    if (selectedPolicy.propertyAddress) {
                        $scope.claimForm.location = selectedPolicy.propertyAddress;
                    }

                    // jQuery highlight on the policy type field (anti-pattern)
                    $('#policyType').addClass('field-highlight');
                    $timeout(function() {
                        $('#policyType').removeClass('field-highlight');
                    }, 1500);
                }
            };

            /**
             * Navigate between form steps
             */
            $scope.nextStep = function() {
                // Validate current step before proceeding
                if (!validateStep($scope.currentStep)) {
                    // Shake the form step using jQuery (anti-pattern)
                    $('.form-step-' + $scope.currentStep).addClass('shake-animation');
                    $timeout(function() {
                        $('.form-step-' + $scope.currentStep).removeClass('shake-animation');
                    }, 600);
                    return;
                }

                if ($scope.currentStep < $scope.totalSteps) {
                    $scope.currentStep++;
                    // Scroll to top with jQuery (anti-pattern)
                    $('html, body').animate({ scrollTop: $('.claim-submit-page').offset().top - 80 }, 300);

                    // Update progress bar with jQuery (anti-pattern - should use ng-style)
                    var progress = ($scope.currentStep / $scope.totalSteps) * 100;
                    $('.progress-bar').css('width', progress + '%').attr('aria-valuenow', progress);
                }
            };

            $scope.prevStep = function() {
                if ($scope.currentStep > 1) {
                    $scope.currentStep--;
                    $('html, body').animate({ scrollTop: $('.claim-submit-page').offset().top - 80 }, 300);

                    var progress = ($scope.currentStep / $scope.totalSteps) * 100;
                    $('.progress-bar').css('width', progress + '%').attr('aria-valuenow', progress);
                }
            };

            /**
             * Validate a form step
             */
            function validateStep(step) {
                $scope.validationErrors = {};

                switch(step) {
                    case 1:
                        if (!$scope.claimForm.policyNumber) {
                            $scope.validationErrors.policyNumber = 'Please select a policy.';
                        }
                        if (!$scope.claimForm.dateOfLoss) {
                            $scope.validationErrors.dateOfLoss = 'Date of loss is required.';
                        }
                        if (!$scope.claimForm.description || $scope.claimForm.description.length < 20) {
                            $scope.validationErrors.description = 'Please provide a detailed description (at least 20 characters).';
                        }
                        break;

                    case 2:
                        if (!$scope.claimForm.location) {
                            $scope.validationErrors.location = 'Location of incident is required.';
                        }
                        if (!$scope.claimForm.estimatedAmount || isNaN($scope.claimForm.estimatedAmount) || parseFloat($scope.claimForm.estimatedAmount) <= 0) {
                            $scope.validationErrors.estimatedAmount = 'Please enter a valid estimated amount.';
                        }
                        break;

                    case 3:
                        if (!$scope.claimForm.contactPhone && !$scope.claimForm.contactEmail) {
                            $scope.validationErrors.contact = 'Please provide at least one contact method.';
                        }
                        break;
                }

                return Object.keys($scope.validationErrors).length === 0;
            }

            /**
             * Submit the claim
             */
            $scope.submitClaim = function() {
                // Final validation
                if (!validateStep(3)) {
                    return;
                }

                $scope.isSubmitting = true;

                // Disable submit button via jQuery (anti-pattern)
                $('#submit-claim-btn').prop('disabled', true).html('<i class="fa fa-spinner fa-spin"></i> Submitting...');

                ClaimService.submitClaim($scope.claimForm)
                    .then(function(newClaim) {
                        $scope.submitSuccess = true;
                        $scope.submittedClaim = newClaim;

                        NotificationService.success(
                            'Claim ' + newClaim.claimNumber + ' has been submitted successfully! ' +
                            'An adjuster will be assigned within 24-48 hours.'
                        );

                        // Broadcast event for other controllers (anti-pattern)
                        $rootScope.$broadcast(EVENTS.CLAIM_SUBMITTED, newClaim);

                        console.log('[ClaimSubmitController] Claim submitted:', newClaim.claimNumber);
                    })
                    .catch(function(error) {
                        NotificationService.error('Failed to submit claim. Please try again or contact support.');
                        console.error('[ClaimSubmitController] Submit error:', error);
                    })
                    .finally(function() {
                        $scope.isSubmitting = false;
                        $('#submit-claim-btn').prop('disabled', false).html('<i class="fa fa-paper-plane"></i> Submit Claim');
                    });
            };

            /**
             * Start a new claim (reset form)
             */
            $scope.startNewClaim = function() {
                $scope.currentStep = 1;
                $scope.submitSuccess = false;
                $scope.submittedClaim = null;
                $scope.claimForm = {
                    policyNumber: '',
                    policyType: '',
                    claimantName: $rootScope.currentUser ? $rootScope.currentUser.firstName + ' ' + $rootScope.currentUser.lastName : '',
                    dateOfLoss: '',
                    description: '',
                    location: '',
                    estimatedAmount: '',
                    injuriesReported: false,
                    policeReportFiled: false,
                    policeReportNumber: '',
                    contactPhone: $rootScope.currentUser ? $rootScope.currentUser.phone || '' : '',
                    contactEmail: $rootScope.currentUser ? $rootScope.currentUser.email || '' : '',
                    preferredContact: 'email',
                    additionalNotes: ''
                };
                $scope.validationErrors = {};

                // Reset progress bar
                $('.progress-bar').css('width', '33.33%');
            };

            /**
             * Go to claims list
             */
            $scope.goToClaims = function() {
                $state.go('claims');
            };

            /**
             * Get today's date in YYYY-MM-DD format for the date input max attribute
             */
            $scope.today = new Date().toISOString().split('T')[0];

            // Watch for description length to show character count
            // (could just use ng-model in template, but this was added as a "feature")
            $scope.descriptionCharCount = 0;
            $scope.$watch('claimForm.description', function(newVal) {
                $scope.descriptionCharCount = newVal ? newVal.length : 0;
            });

            // Deep watch entire form for "unsaved changes" detection (overkill anti-pattern)
            var formPristine = true;
            $scope.$watch('claimForm', function(newVal, oldVal) {
                if (!formPristine && newVal !== oldVal) {
                    // Would normally warn on navigation... but this was never fully implemented
                    // TODO: Implement unsaved changes warning (JIRA-4567)
                }
                formPristine = false;
            }, true);

            // Initialize
            loadPolicies();

            console.log('[ClaimSubmitController] Initialized');
        }
    ]);
