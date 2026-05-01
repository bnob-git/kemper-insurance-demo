/**
 * Application Routing Configuration
 * Uses UI-Router for state-based routing
 *
 * @author jthompson
 * @date 2016-08-14
 * Updated: 2018-03-22 - migrated from $stateProvider to $stateRegistry (sort of)
 */

'use strict';

angular.module('kemperInsurance')

    .config([
        '$stateProvider',
        '$urlRouterProvider',
        '$locationProvider',
        '$httpProvider',
        function($stateProvider, $urlRouterProvider, $locationProvider, $httpProvider) {

            // NOTE: We tried html5Mode once but it broke everything on refresh
            // $locationProvider.html5Mode(true);
            $locationProvider.hashPrefix('');

            // Register the HTTP interceptor
            $httpProvider.interceptors.push('HttpInterceptorService');

            // Default route
            $urlRouterProvider.otherwise('/login');

            // State definitions
            $stateProvider

                .state('login', {
                    url: '/login',
                    templateUrl: 'app/features/auth/login.template.html',
                    controller: 'LoginController',
                    data: {
                        pageTitle: 'Sign In',
                        requiresAuth: false
                    }
                })

                .state('dashboard', {
                    url: '/dashboard',
                    templateUrl: 'app/features/dashboard/dashboard.template.html',
                    controller: 'DashboardController',
                    data: {
                        pageTitle: 'Dashboard',
                        requiresAuth: true
                    }
                })

                .state('policies', {
                    url: '/policies',
                    templateUrl: 'app/features/policies/policy-list.template.html',
                    controller: 'PolicyListController',
                    data: {
                        pageTitle: 'My Policies',
                        requiresAuth: true
                    }
                })

                .state('policyDetail', {
                    url: '/policies/:policyId',
                    templateUrl: 'app/features/policies/policy-detail.template.html',
                    controller: 'PolicyDetailController',
                    data: {
                        pageTitle: 'Policy Details',
                        requiresAuth: true
                    }
                })

                .state('claims', {
                    url: '/claims',
                    templateUrl: 'app/features/claims/claim-list.template.html',
                    controller: 'ClaimListController',
                    data: {
                        pageTitle: 'My Claims',
                        requiresAuth: true
                    }
                })

                .state('claimSubmit', {
                    url: '/claims/new',
                    templateUrl: 'app/features/claims/claim-submit.template.html',
                    controller: 'ClaimSubmitController',
                    data: {
                        pageTitle: 'Submit a Claim',
                        requiresAuth: true
                    }
                });
        }
    ]);
