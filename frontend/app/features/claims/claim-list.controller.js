/**
 * Claim List Controller
 *
 * Displays all insurance claims with filtering and status tracking.
 * Another controller using $scope pattern (legacy).
 *
 * @author dchen
 * @date 2016-10-20
 * Updated: 2017-07-12 - added status filter
 * Updated: 2018-09-05 - added timeline view (never finished - JIRA-3890)
 */

'use strict';

angular.module('kemperInsurance')
    .controller('ClaimListController', [
        '$scope',
        '$rootScope',
        '$state',
        '$timeout',
        'ClaimService',
        'NotificationService',
        'CLAIM_STATUSES',
        'EVENTS',
        function($scope, $rootScope, $state, $timeout, ClaimService, NotificationService, CLAIM_STATUSES, EVENTS) {

            $scope.pageTitle = 'My Claims';
            $scope.isLoading = true;
            $scope.claims = [];
            $scope.filteredClaims = [];
            $scope.claimStatuses = CLAIM_STATUSES;
            $scope.viewMode = 'table'; // 'table' or 'cards'

            // Filter model
            $scope.filters = {
                searchQuery: '',
                status: '',
                sortBy: 'dateReported',
                sortReverse: true // newest first
            };

            /**
             * Load all claims
             */
            function loadClaims() {
                $scope.isLoading = true;

                ClaimService.getAllClaims()
                    .then(function(claims) {
                        $scope.claims = claims;
                        applyFilters();
                    })
                    .catch(function(error) {
                        NotificationService.error('Failed to load claims. Please try again.');
                        console.error('[ClaimListController] Error:', error);
                    })
                    .finally(function() {
                        $scope.isLoading = false;
                    });
            }

            /**
             * Apply filters
             */
            function applyFilters() {
                var result = angular.copy($scope.claims);

                // Search filter
                if ($scope.filters.searchQuery) {
                    var q = $scope.filters.searchQuery.toLowerCase();
                    result = result.filter(function(claim) {
                        return claim.claimNumber.toLowerCase().indexOf(q) > -1 ||
                               claim.description.toLowerCase().indexOf(q) > -1 ||
                               claim.claimantName.toLowerCase().indexOf(q) > -1 ||
                               claim.policyNumber.toLowerCase().indexOf(q) > -1;
                    });
                }

                // Status filter
                if ($scope.filters.status) {
                    result = result.filter(function(claim) {
                        return claim.status === $scope.filters.status;
                    });
                }

                // Sorting (manual instead of using orderBy filter - inconsistent with policy list)
                var sortField = $scope.filters.sortBy;
                var reverse = $scope.filters.sortReverse;
                result.sort(function(a, b) {
                    var valA = a[sortField];
                    var valB = b[sortField];

                    if (typeof valA === 'string') valA = valA.toLowerCase();
                    if (typeof valB === 'string') valB = valB.toLowerCase();

                    if (valA < valB) return reverse ? 1 : -1;
                    if (valA > valB) return reverse ? -1 : 1;
                    return 0;
                });

                $scope.filteredClaims = result;
            }

            // Watch filters (deep watch - performance anti-pattern)
            $scope.$watch('filters', function(newVal, oldVal) {
                if (newVal !== oldVal) {
                    applyFilters();
                }
            }, true);

            /**
             * Sort by column
             */
            $scope.sortBy = function(field) {
                if ($scope.filters.sortBy === field) {
                    $scope.filters.sortReverse = !$scope.filters.sortReverse;
                } else {
                    $scope.filters.sortBy = field;
                    $scope.filters.sortReverse = false;
                }
            };

            $scope.getSortIcon = function(field) {
                if ($scope.filters.sortBy !== field) return 'fa-sort';
                return $scope.filters.sortReverse ? 'fa-sort-desc' : 'fa-sort-asc';
            };

            /**
             * Toggle view mode
             */
            $scope.setViewMode = function(mode) {
                $scope.viewMode = mode;
                // jQuery animation (anti-pattern)
                if (mode === 'cards') {
                    $timeout(function() {
                        $('.claim-card').css('opacity', 0).each(function(i) {
                            $(this).delay(i * 80).animate({ opacity: 1 }, 300);
                        });
                    }, 50);
                }
            };

            /**
             * Navigate to submit new claim
             */
            $scope.submitNewClaim = function() {
                $state.go('claimSubmit');
            };

            /**
             * Get status label class (DUPLICATED again... sigh)
             */
            $scope.getStatusClass = function(status) {
                var classMap = {
                    'Open': 'label-info',
                    'InReview': 'label-warning',
                    'Settled': 'label-success',
                    'Denied': 'label-danger'
                };
                return classMap[status] || 'label-default';
            };

            /**
             * Get status display name
             */
            $scope.getStatusDisplayName = function(status) {
                var nameMap = {
                    'Open': 'Open',
                    'InReview': 'In Review',
                    'Settled': 'Settled',
                    'Denied': 'Denied'
                };
                return nameMap[status] || status;
            };

            /**
             * Get status icon
             */
            $scope.getStatusIcon = function(status) {
                var iconMap = {
                    'Open': 'fa-folder-open-o',
                    'InReview': 'fa-clock-o',
                    'Settled': 'fa-check-circle',
                    'Denied': 'fa-times-circle'
                };
                return iconMap[status] || 'fa-question-circle';
            };

            /**
             * Clear filters
             */
            $scope.clearFilters = function() {
                $scope.filters = {
                    searchQuery: '',
                    status: '',
                    sortBy: 'dateReported',
                    sortReverse: true
                };
            };

            /**
             * Get claim status counts for summary badges
             */
            $scope.getStatusCount = function(status) {
                return $scope.claims.filter(function(c) {
                    return c.status === status;
                }).length;
            };

            // Listen for new claim submissions to refresh list
            var unbindClaimSubmitted = $rootScope.$on(EVENTS.CLAIM_SUBMITTED, function() {
                loadClaims();
                NotificationService.success('A new claim has been submitted and added to the list.');
            });

            // Clean up event listener on scope destroy
            $scope.$on('$destroy', function() {
                unbindClaimSubmitted();
            });

            // Initialize
            loadClaims();

            console.log('[ClaimListController] Initialized');
        }
    ]);
