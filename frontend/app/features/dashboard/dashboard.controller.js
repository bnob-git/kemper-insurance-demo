/**
 * Dashboard Controller
 *
 * Shows overview of policies, claims, and recent activity.
 * This controller is a good example of anti-patterns:
 * - Uses $scope instead of controllerAs
 * - Makes direct $http calls instead of using services
 * - Uses $rootScope for data sharing
 * - Deep watches on objects
 * - jQuery DOM manipulation
 *
 * @author dchen
 * @date 2016-09-20
 * Updated: 2017-11-03 - added summary stats
 * Updated: 2018-06-15 - fixed NaN in premium total (JIRA-3456)
 */

'use strict';

angular.module('kemperInsurance')
    .controller('DashboardController', [
        '$scope',
        '$rootScope',
        '$timeout',
        '$http',
        '$state',
        'PolicyService',
        'ClaimService',
        'NotificationService',
        'APP_CONFIG',
        'EVENTS',
        function($scope, $rootScope, $timeout, $http, $state, PolicyService, ClaimService, NotificationService, APP_CONFIG, EVENTS) {

            // Page title
            $scope.pageTitle = 'Dashboard';

            // Loading states
            $scope.isLoadingPolicies = true;
            $scope.isLoadingClaims = true;
            $scope.isLoadingActivity = true;

            // Data containers
            $scope.policies = [];
            $scope.recentClaims = [];
            $scope.recentActivity = [];
            $scope.summaryStats = {
                totalPolicies: 0,
                activePolicies: 0,
                totalPremium: 0,
                openClaims: 0,
                pendingClaims: 0,
                totalClaimAmount: 0
            };

            // Greeting based on time of day (computed with jQuery... for some reason)
            var hour = new Date().getHours();
            if (hour < 12) {
                $scope.greeting = 'Good morning';
            } else if (hour < 17) {
                $scope.greeting = 'Good afternoon';
            } else {
                $scope.greeting = 'Good evening';
            }

            /**
             * Load policies
             * Uses service (good practice - but we also do direct $http elsewhere)
             */
            function loadPolicies() {
                $scope.isLoadingPolicies = true;
                PolicyService.getAllPolicies()
                    .then(function(policies) {
                        $scope.policies = policies;
                        calculatePolicyStats(policies);

                        // Animate the stats cards using jQuery (anti-pattern)
                        $timeout(function() {
                            $('.stats-card').each(function(index) {
                                $(this).delay(index * 100).animate({ opacity: 1 }, 400);
                            });
                        }, 100);
                    })
                    .catch(function(error) {
                        NotificationService.error('Failed to load policies. Please try again.');
                        console.error('[DashboardController] Error loading policies:', error);
                    })
                    .finally(function() {
                        $scope.isLoadingPolicies = false;
                    });
            }

            /**
             * Load recent claims
             */
            function loadClaims() {
                $scope.isLoadingClaims = true;
                ClaimService.getAllClaims()
                    .then(function(claims) {
                        // Only show last 5 claims on dashboard
                        $scope.recentClaims = claims.slice(0, 5);
                        calculateClaimStats(claims);
                    })
                    .catch(function(error) {
                        NotificationService.error('Failed to load claims.');
                        console.error('[DashboardController] Error loading claims:', error);
                    })
                    .finally(function() {
                        $scope.isLoadingClaims = false;
                    });
            }

            /**
             * Load recent activity
             * This uses direct $http call instead of a service (anti-pattern for demo)
             * Since there's no real API, we just mock it inline
             */
            function loadRecentActivity() {
                $scope.isLoadingActivity = true;

                // Simulating a direct $http call (anti-pattern - should use a service)
                // In the real app this would be: $http.get(APP_CONFIG.API_BASE_URL + '/activity')
                $timeout(function() {
                    $scope.recentActivity = [
                        {
                            id: 1,
                            type: 'policy',
                            icon: 'fa-file-text-o',
                            message: 'Policy KP-2024-001 renewed successfully',
                            timestamp: '2024-01-15T14:30:00Z',
                            color: 'success'
                        },
                        {
                            id: 2,
                            type: 'claim',
                            icon: 'fa-folder-open-o',
                            message: 'Claim CLM-2024-003 status changed to In Review',
                            timestamp: '2024-01-14T09:15:00Z',
                            color: 'info'
                        },
                        {
                            id: 3,
                            type: 'payment',
                            icon: 'fa-credit-card',
                            message: 'Payment of $1,247.50 received for policy KP-2023-005',
                            timestamp: '2024-01-13T16:45:00Z',
                            color: 'success'
                        },
                        {
                            id: 4,
                            type: 'claim',
                            icon: 'fa-folder-open-o',
                            message: 'New claim CLM-2024-005 submitted',
                            timestamp: '2024-01-12T11:20:00Z',
                            color: 'warning'
                        },
                        {
                            id: 5,
                            type: 'policy',
                            icon: 'fa-exclamation-triangle',
                            message: 'Policy KP-2023-008 expiring in 30 days',
                            timestamp: '2024-01-11T08:00:00Z',
                            color: 'warning'
                        },
                        {
                            id: 6,
                            type: 'system',
                            icon: 'fa-info-circle',
                            message: 'System maintenance scheduled for Jan 20, 2024',
                            timestamp: '2024-01-10T12:00:00Z',
                            color: 'info'
                        }
                    ];
                    $scope.isLoadingActivity = false;
                }, 600);
            }

            /**
             * Calculate policy summary statistics
             */
            function calculatePolicyStats(policies) {
                $scope.summaryStats.totalPolicies = policies.length;
                $scope.summaryStats.activePolicies = 0;
                $scope.summaryStats.totalPremium = 0;

                // Using forEach instead of reduce (older style)
                angular.forEach(policies, function(policy) {
                    if (policy.status === 'Active') {
                        $scope.summaryStats.activePolicies++;
                    }
                    // FIXME: premium was sometimes a string, added parseFloat in 2018
                    $scope.summaryStats.totalPremium += parseFloat(policy.premium) || 0;
                });
            }

            /**
             * Calculate claim summary statistics
             */
            function calculateClaimStats(claims) {
                $scope.summaryStats.openClaims = 0;
                $scope.summaryStats.pendingClaims = 0;
                $scope.summaryStats.totalClaimAmount = 0;

                for (var i = 0; i < claims.length; i++) {
                    if (claims[i].status === 'Open') {
                        $scope.summaryStats.openClaims++;
                    }
                    if (claims[i].status === 'InReview') {
                        $scope.summaryStats.pendingClaims++;
                    }
                    $scope.summaryStats.totalClaimAmount += parseFloat(claims[i].amount) || 0;
                }
            }

            /**
             * Navigation helpers
             */
            $scope.goToPolicies = function() {
                $state.go('policies');
            };

            $scope.goToClaims = function() {
                $state.go('claims');
            };

            $scope.goToPolicy = function(policyId) {
                $state.go('policyDetail', { policyId: policyId });
            };

            $scope.submitNewClaim = function() {
                $state.go('claimSubmit');
            };

            /**
             * Get status label class
             * TODO: This is duplicated in several controllers - should be a service or filter
             */
            $scope.getStatusClass = function(status) {
                switch(status) {
                    case 'Active':
                    case 'Settled':
                        return 'label-success';
                    case 'Pending':
                    case 'InReview':
                        return 'label-warning';
                    case 'Open':
                        return 'label-info';
                    case 'Cancelled':
                    case 'Denied':
                        return 'label-danger';
                    case 'Expired':
                        return 'label-default';
                    default:
                        return 'label-default';
                }
            };

            // Deep watch on summaryStats (performance anti-pattern)
            // This was added to "fix" a display issue but it's unnecessary
            $scope.$watch('summaryStats', function(newVal, oldVal) {
                if (newVal !== oldVal) {
                    console.log('[DashboardController] Summary stats updated:', newVal);
                    // Update DOM directly with jQuery (anti-pattern)
                    $timeout(function() {
                        $('#total-premium').text('$' + newVal.totalPremium.toFixed(2));
                    });
                }
            }, true); // deep watch = true

            // Listen for claim submitted events to refresh data
            $scope.$on(EVENTS.CLAIM_SUBMITTED, function() {
                loadClaims();
            });

            // Initialize - load all data
            loadPolicies();
            loadClaims();
            loadRecentActivity();

            console.log('[DashboardController] Initialized for user:', $rootScope.currentUser ? $rootScope.currentUser.firstName : 'unknown');
        }
    ]);
