/**
 * HTTP Interceptor Service
 * Attaches auth token to all outgoing requests and handles common errors.
 *
 * Registered in app.config.js via $httpProvider.interceptors
 *
 * @author jthompson
 * @date 2016-11-02
 */

'use strict';

angular.module('kemperInsurance')
    .factory('HttpInterceptorService', [
        '$q',
        '$injector',  // using $injector to avoid circular dependency with $http
        'APP_CONFIG',
        function($q, $injector, APP_CONFIG) {

            var interceptor = {};

            /**
             * Request interceptor - add auth headers
             */
            interceptor.request = function(config) {
                // Only add token for our API calls
                // NOTE: this check is a bit fragile - relies on URL containing our API domain
                if (config.url && config.url.indexOf(APP_CONFIG.API_BASE_URL) !== -1) {
                    var StorageService = $injector.get('StorageService');
                    var token = StorageService.get('authToken');

                    if (token) {
                        config.headers = config.headers || {};
                        config.headers['Authorization'] = 'Bearer ' + token;
                        config.headers['X-Kemper-Client'] = 'agent-portal/' + APP_CONFIG.APP_VERSION;
                    }

                    // Set timeout
                    config.timeout = config.timeout || APP_CONFIG.API_TIMEOUT;
                }

                return config;
            };

            /**
             * Request error handler
             */
            interceptor.requestError = function(rejection) {
                console.error('[HttpInterceptor] Request error:', rejection);
                return $q.reject(rejection);
            };

            /**
             * Response interceptor - currently just passes through
             */
            interceptor.response = function(response) {
                // TODO: Add response logging for debugging (JIRA-3201)
                return response;
            };

            /**
             * Response error handler
             * Handles 401, 403, 500, etc.
             */
            interceptor.responseError = function(rejection) {
                var status = rejection.status;
                var NotificationService = $injector.get('NotificationService');
                var $rootScope = $injector.get('$rootScope');

                switch (status) {
                    case 401:
                        // Unauthorized - token expired or invalid
                        console.warn('[HttpInterceptor] 401 Unauthorized - logging out');
                        $rootScope.$broadcast('user:logout');
                        NotificationService.error('Your session has expired. Please log in again.');
                        break;

                    case 403:
                        NotificationService.error('You do not have permission to perform this action.');
                        break;

                    case 404:
                        // Don't show notification for 404s - let the controller handle it
                        console.warn('[HttpInterceptor] 404 Not Found:', rejection.config.url);
                        break;

                    case 500:
                    case 502:
                    case 503:
                        NotificationService.error(
                            'A server error occurred. Please try again later or contact support at ' +
                            APP_CONFIG.SUPPORT_PHONE + '.'
                        );
                        break;

                    case -1:
                        // Network error / timeout
                        NotificationService.warning('Network error. Please check your connection and try again.');
                        break;

                    default:
                        // Don't show notification for other errors
                        console.error('[HttpInterceptor] Unhandled error status:', status);
                }

                return $q.reject(rejection);
            };

            return interceptor;
        }
    ]);
