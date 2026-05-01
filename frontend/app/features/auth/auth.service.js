/**
 * Authentication Service
 * Handles login, logout, and token management
 *
 * Uses mock data since there's no real backend.
 * In production this would hit /api/auth/login endpoint.
 *
 * @author jthompson
 * @date 2016-08-14
 */

'use strict';

angular.module('kemperInsurance')
    .factory('AuthService', [
        '$q',
        '$timeout',
        '$rootScope',
        'StorageService',
        'EVENTS',
        function($q, $timeout, $rootScope, StorageService, EVENTS) {

            var service = {};

            // Mock users database
            var _mockUsers = [
                {
                    id: 1,
                    email: 'jsmith@kemper.com',
                    password: 'password123',
                    firstName: 'John',
                    lastName: 'Smith',
                    agentCode: 'KA-4521',
                    role: 'agent',
                    region: 'Midwest',
                    phone: '(312) 555-0142'
                },
                {
                    id: 2,
                    email: 'admin@kemper.com',
                    password: 'admin123',
                    firstName: 'Sarah',
                    lastName: 'Johnson',
                    agentCode: 'KA-0001',
                    role: 'admin',
                    region: 'National',
                    phone: '(212) 555-0198'
                },
                {
                    id: 3,
                    email: 'mgarcia@email.com',
                    password: 'customer123',
                    firstName: 'Maria',
                    lastName: 'Garcia',
                    agentCode: null,
                    role: 'customer',
                    region: null,
                    phone: '(555) 555-0167'
                }
            ];

            /**
             * Authenticate user with email and password
             * @param {string} email
             * @param {string} password
             * @returns {Promise}
             */
            service.login = function(email, password) {
                var deferred = $q.defer();

                // Simulate API call delay
                $timeout(function() {
                    var user = null;

                    // Find matching user
                    for (var i = 0; i < _mockUsers.length; i++) {
                        if (_mockUsers[i].email === email && _mockUsers[i].password === password) {
                            user = angular.copy(_mockUsers[i]);
                            break;
                        }
                    }

                    if (user) {
                        // Don't store password
                        delete user.password;

                        // Generate fake token
                        var token = 'eyJhbGciOiJIUzI1NiJ9.' + btoa(JSON.stringify({
                            userId: user.id,
                            email: user.email,
                            role: user.role,
                            exp: Date.now() + 1800000
                        }));

                        // Store in localStorage
                        StorageService.set('authToken', token);
                        StorageService.set('currentUser', user);

                        // Broadcast login event
                        $rootScope.$broadcast(EVENTS.USER_LOGIN, user);

                        deferred.resolve({
                            user: user,
                            token: token
                        });
                    } else {
                        deferred.reject({
                            message: 'Invalid email or password. Please try again.',
                            code: 'INVALID_CREDENTIALS'
                        });
                    }
                }, 800); // Simulate network latency

                return deferred.promise;
            };

            /**
             * Log out current user
             */
            service.logout = function() {
                StorageService.remove('authToken');
                StorageService.remove('currentUser');
                $rootScope.$broadcast(EVENTS.USER_LOGOUT);
            };

            /**
             * Get current user from storage
             */
            service.getCurrentUser = function() {
                return StorageService.getObject('currentUser');
            };

            /**
             * Check if user is authenticated
             */
            service.isAuthenticated = function() {
                return !!StorageService.get('authToken');
            };

            /**
             * Check if current user has a specific role
             */
            service.hasRole = function(role) {
                var user = service.getCurrentUser();
                return user && user.role === role;
            };

            return service;
        }
    ]);
