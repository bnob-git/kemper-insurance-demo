/**
 * Kemper Insurance Agent Portal
 * Main Application Module
 *
 * @description Primary AngularJS module for the Kemper Insurance portal.
 *              Originally written circa 2016, updated to AngularJS 1.8.x in 2020.
 *
 * TODO: Consider migrating to Angular (v2+) - Jake mentioned this in Q3 2019 planning
 * TODO: Remove jQuery dependency - it's only used in a few places
 */

'use strict';

// NOTE: angular.module with second param creates, without retrieves
var app = angular.module('kemperInsurance', [
    'ui.router',
    'ngAnimate',
    'ngSanitize'
]);

// Global error handler - old school way
// TODO: This should really be a proper error handling service
app.config(['$provide', function($provide) {
    $provide.decorator('$exceptionHandler', ['$delegate', function($delegate) {
        return function(exception, cause) {
            $delegate(exception, cause);
            // Log to console with prefix for easy grep in production logs
            console.error('[KemperPortal] Unhandled exception:', exception.message);
            // TODO: Send to server-side logging endpoint (JIRA-4521)
        };
    }]);
}]);

// Run block - executes after injector is created
app.run([
    '$rootScope',
    '$state',
    '$transitions',
    'StorageService',
    function($rootScope, $state, $transitions, StorageService) {

        // Store current user on rootScope (anti-pattern but used everywhere)
        $rootScope.currentUser = StorageService.getObject('currentUser') || null;
        $rootScope.isAuthenticated = !!$rootScope.currentUser;

        // Global loading state on rootScope (anti-pattern)
        $rootScope.isLoading = false;

        // Route guard - check auth on every transition
        $transitions.onBefore({}, function(transition) {
            var toState = transition.to();

            // If going to a protected route and not logged in, redirect to login
            if (toState.name !== 'login' && !$rootScope.isAuthenticated) {
                return transition.router.stateService.target('login');
            }

            // If already logged in and going to login, redirect to dashboard
            if (toState.name === 'login' && $rootScope.isAuthenticated) {
                return transition.router.stateService.target('dashboard');
            }
        });

        // Track state changes for loading indicator
        // NOTE: using $transitions hooks instead of deprecated $stateChangeStart
        $transitions.onStart({}, function() {
            $rootScope.isLoading = true;
        });

        $transitions.onSuccess({}, function(transition) {
            $rootScope.isLoading = false;
            $rootScope.currentStateName = transition.to().name;

            // Scroll to top on route change - uses jQuery (anti-pattern)
            $('html, body').animate({ scrollTop: 0 }, 200);
        });

        $transitions.onError({}, function() {
            $rootScope.isLoading = false;
        });

        // Listen for login/logout events via $rootScope (anti-pattern)
        $rootScope.$on('user:login', function(event, user) {
            $rootScope.currentUser = user;
            $rootScope.isAuthenticated = true;
        });

        $rootScope.$on('user:logout', function() {
            $rootScope.currentUser = null;
            $rootScope.isAuthenticated = false;
            StorageService.remove('currentUser');
            StorageService.remove('authToken');
            $state.go('login');
        });

        // Debug mode - TODO: remove before prod deploy (this has been here since 2017...)
        $rootScope.debugMode = false;

        console.log('[KemperPortal] Application initialized successfully.');
    }
]);
