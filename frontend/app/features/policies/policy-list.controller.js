/**
 * Policy List Controller
 *
 * Displays all policies with filtering and sorting capabilities.
 *
 * NOTE: Uses $scope pattern (legacy)
 * NOTE: Some direct $http usage mixed with service calls (inconsistent)
 *
 * @author mrodriguez
 * @date 2016-09-15
 * Updated: 2017-04-20 - added search and filter
 * Updated: 2018-11-08 - added export functionality stub
 */

'use strict';

angular.module('kemperInsurance')
    .controller('PolicyListController', [
        '$scope',
        '$rootScope',
        '$state',
        '$timeout',
        '$filter',
        'PolicyService',
        'NotificationService',
        'POLICY_TYPES',
        'POLICY_STATUSES',
        function($scope, $rootScope, $state, $timeout, $filter, PolicyService, NotificationService, POLICY_TYPES, POLICY_STATUSES) {

            // Page state
            $scope.pageTitle = 'My Policies';
            $scope.isLoading = true;
            $scope.policies = [];
            $scope.filteredPolicies = [];

            // Filter options
            $scope.policyTypes = POLICY_TYPES;
            $scope.policyStatuses = POLICY_STATUSES;

            // Filter model
            $scope.filters = {
                searchQuery: '',
                coverageType: '',
                status: '',
                sortBy: 'policyNumber',
                sortReverse: false
            };

            // Pagination
            $scope.pagination = {
                currentPage: 1,
                itemsPerPage: 10,
                totalItems: 0,
                totalPages: 0
            };

            /**
             * Load all policies
             */
            function loadPolicies() {
                $scope.isLoading = true;

                PolicyService.getAllPolicies()
                    .then(function(policies) {
                        $scope.policies = policies;
                        applyFilters();

                        // jQuery highlight effect on load (anti-pattern)
                        $timeout(function() {
                            $('.policy-table tbody tr').css('opacity', 0).each(function(i) {
                                $(this).delay(i * 50).animate({ opacity: 1 }, 300);
                            });
                        }, 100);
                    })
                    .catch(function(error) {
                        NotificationService.error('Failed to load policies. Please try again.');
                        console.error('[PolicyListController] Error:', error);
                    })
                    .finally(function() {
                        $scope.isLoading = false;
                    });
            }

            /**
             * Apply filters to the policy list
             * This is called on every filter change via $watch (anti-pattern)
             */
            function applyFilters() {
                var result = angular.copy($scope.policies);

                // Text search filter
                if ($scope.filters.searchQuery) {
                    var query = $scope.filters.searchQuery.toLowerCase();
                    result = result.filter(function(policy) {
                        return policy.policyNumber.toLowerCase().indexOf(query) > -1 ||
                               policy.holderName.toLowerCase().indexOf(query) > -1 ||
                               policy.description.toLowerCase().indexOf(query) > -1;
                    });
                }

                // Coverage type filter
                if ($scope.filters.coverageType) {
                    result = result.filter(function(policy) {
                        return policy.coverageType === $scope.filters.coverageType;
                    });
                }

                // Status filter
                if ($scope.filters.status) {
                    result = result.filter(function(policy) {
                        return policy.status === $scope.filters.status;
                    });
                }

                // Sorting
                result = $filter('orderBy')(result, $scope.filters.sortBy, $scope.filters.sortReverse);

                // Update pagination
                $scope.pagination.totalItems = result.length;
                $scope.pagination.totalPages = Math.ceil(result.length / $scope.pagination.itemsPerPage);

                // Ensure current page is valid
                if ($scope.pagination.currentPage > $scope.pagination.totalPages) {
                    $scope.pagination.currentPage = 1;
                }

                // Apply pagination
                var startIndex = ($scope.pagination.currentPage - 1) * $scope.pagination.itemsPerPage;
                $scope.filteredPolicies = result.slice(startIndex, startIndex + $scope.pagination.itemsPerPage);
            }

            /**
             * Deep watch on filters object (performance anti-pattern)
             * Every keystroke triggers this watcher
             */
            $scope.$watch('filters', function(newVal, oldVal) {
                if (newVal !== oldVal) {
                    $scope.pagination.currentPage = 1; // Reset to first page on filter change
                    applyFilters();
                }
            }, true); // deep watch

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

            /**
             * Get sort icon class
             */
            $scope.getSortIcon = function(field) {
                if ($scope.filters.sortBy !== field) return 'fa-sort';
                return $scope.filters.sortReverse ? 'fa-sort-desc' : 'fa-sort-asc';
            };

            /**
             * Pagination controls
             */
            $scope.goToPage = function(page) {
                if (page >= 1 && page <= $scope.pagination.totalPages) {
                    $scope.pagination.currentPage = page;
                    applyFilters();

                    // Scroll to top of table with jQuery (anti-pattern)
                    $('html, body').animate({
                        scrollTop: $('.policy-table').offset().top - 80
                    }, 300);
                }
            };

            $scope.getPageNumbers = function() {
                var pages = [];
                for (var i = 1; i <= $scope.pagination.totalPages; i++) {
                    pages.push(i);
                }
                return pages;
            };

            /**
             * Navigate to policy detail
             */
            $scope.viewPolicy = function(policyId) {
                $state.go('policyDetail', { policyId: policyId });
            };

            /**
             * Clear all filters
             */
            $scope.clearFilters = function() {
                $scope.filters = {
                    searchQuery: '',
                    coverageType: '',
                    status: '',
                    sortBy: 'policyNumber',
                    sortReverse: false
                };
            };

            /**
             * Get status label class (duplicated from dashboard - TODO: make shared)
             */
            $scope.getStatusClass = function(status) {
                var classMap = {
                    'Active': 'label-success',
                    'Pending': 'label-warning',
                    'Cancelled': 'label-danger',
                    'Expired': 'label-default'
                };
                return classMap[status] || 'label-default';
            };

            /**
             * Get coverage type icon
             */
            $scope.getCoverageIcon = function(type) {
                var iconMap = {
                    'Auto': 'fa-car',
                    'Home': 'fa-home',
                    'Life': 'fa-heart',
                    'Commercial': 'fa-building'
                };
                return iconMap[type] || 'fa-file-text-o';
            };

            /**
             * Export policies to CSV
             * TODO: Actually implement this (JIRA-4230)
             */
            $scope.exportToCsv = function() {
                NotificationService.info('Export feature coming soon!');
                // This was supposed to be implemented in Sprint 18...
                console.warn('[PolicyListController] exportToCsv not yet implemented');
            };

            // Initialize
            loadPolicies();

            console.log('[PolicyListController] Initialized');
        }
    ]);
