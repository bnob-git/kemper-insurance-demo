/**
 * Policy Detail Controller
 *
 * Shows detailed information for a single policy.
 * Mixes service calls with direct DOM manipulation (anti-patterns).
 *
 * @author mrodriguez
 * @date 2016-10-01
 * Updated: 2017-05-10 - added tab support
 */

'use strict';

angular.module('kemperInsurance')
    .controller('PolicyDetailController', [
        '$scope',
        '$rootScope',
        '$state',
        '$stateParams',
        '$timeout',
        'PolicyService',
        'ClaimService',
        'NotificationService',
        function($scope, $rootScope, $state, $stateParams, $timeout, PolicyService, ClaimService, NotificationService) {

            // State
            $scope.isLoading = true;
            $scope.policy = null;
            $scope.relatedClaims = [];
            $scope.activeTab = 'details';
            $scope.policyNotFound = false;

            // Get policy ID from route params
            var policyId = $stateParams.policyId;

            /**
             * Load policy details
             */
            function loadPolicy() {
                $scope.isLoading = true;

                PolicyService.getPolicyById(policyId)
                    .then(function(policy) {
                        $scope.policy = policy;
                        $scope.pageTitle = 'Policy ' + policy.policyNumber;

                        // Update browser title via jQuery (anti-pattern)
                        $(document).attr('title', 'Kemper Insurance - ' + policy.policyNumber);

                        // Load related claims
                        loadRelatedClaims(policy.policyNumber);
                    })
                    .catch(function(error) {
                        console.error('[PolicyDetailController] Error loading policy:', error);
                        $scope.policyNotFound = true;
                        NotificationService.error('Policy not found.');
                    })
                    .finally(function() {
                        $scope.isLoading = false;
                    });
            }

            /**
             * Load claims related to this policy
             */
            function loadRelatedClaims(policyNumber) {
                ClaimService.getClaimsByPolicy(policyNumber)
                    .then(function(claims) {
                        $scope.relatedClaims = claims;
                    })
                    .catch(function(err) {
                        console.warn('[PolicyDetailController] Error loading related claims:', err);
                    });
            }

            /**
             * Switch active tab
             */
            $scope.setActiveTab = function(tabName) {
                $scope.activeTab = tabName;

                // jQuery tab animation (anti-pattern)
                $('.tab-pane').hide();
                $('#tab-' + tabName).fadeIn(300);
            };

            /**
             * Go back to policy list
             */
            $scope.goBack = function() {
                $state.go('policies');
            };

            /**
             * Navigate to file a claim for this policy
             */
            $scope.fileClaim = function() {
                $state.go('claimSubmit', {}, { /* no params needed, user will select policy */ });
            };

            /**
             * Print policy details
             * Uses jQuery / window.print (quick and dirty)
             */
            $scope.printPolicy = function() {
                // Add print-specific class via jQuery (anti-pattern)
                $('body').addClass('printing');
                window.print();
                $timeout(function() {
                    $('body').removeClass('printing');
                }, 1000);
            };

            /**
             * Get status label class
             * TODO: DUPLICATED from dashboard and policy-list controllers
             *       This really needs to be a shared service or filter
             */
            $scope.getStatusClass = function(status) {
                switch(status) {
                    case 'Active': return 'label-success';
                    case 'Pending': return 'label-warning';
                    case 'Cancelled': return 'label-danger';
                    case 'Expired': return 'label-default';
                    case 'Open': return 'label-info';
                    case 'InReview': return 'label-warning';
                    case 'Settled': return 'label-success';
                    case 'Denied': return 'label-danger';
                    default: return 'label-default';
                }
            };

            /**
             * Get coverage type icon
             */
            $scope.getCoverageIcon = function(type) {
                var icons = {
                    'Auto': 'fa-car',
                    'Home': 'fa-home',
                    'Life': 'fa-heart',
                    'Commercial': 'fa-building'
                };
                return icons[type] || 'fa-file-text-o';
            };

            /**
             * Check if policy is expiring soon (within 60 days)
             */
            $scope.isExpiringSoon = function() {
                if (!$scope.policy) return false;
                var expDate = new Date($scope.policy.expirationDate);
                var now = new Date();
                var daysUntilExpiry = Math.ceil((expDate - now) / (1000 * 60 * 60 * 24));
                return daysUntilExpiry > 0 && daysUntilExpiry <= 60;
            };

            /**
             * Calculate days until expiration
             */
            $scope.daysUntilExpiry = function() {
                if (!$scope.policy) return 0;
                var expDate = new Date($scope.policy.expirationDate);
                var now = new Date();
                return Math.ceil((expDate - now) / (1000 * 60 * 60 * 24));
            };

            // Watch policy for changes and log (unnecessary deep watch)
            $scope.$watch('policy', function(newVal) {
                if (newVal) {
                    console.log('[PolicyDetailController] Policy data loaded:', newVal.policyNumber);
                }
            }, true);

            // Initialize
            if (policyId) {
                loadPolicy();
            } else {
                $scope.policyNotFound = true;
                $scope.isLoading = false;
            }

            console.log('[PolicyDetailController] Initialized for policy:', policyId);
        }
    ]);
