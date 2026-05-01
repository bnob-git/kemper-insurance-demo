/**
 * Login Controller
 *
 * Uses $scope (not controllerAs) - this is the old way of doing things
 *
 * @author jthompson
 * @date 2016-08-14
 */

'use strict';

angular.module('kemperInsurance')
    .controller('LoginController', [
        '$scope',
        '$state',
        '$rootScope',
        'AuthService',
        'NotificationService',
        function($scope, $state, $rootScope, AuthService, NotificationService) {

            // Initialize scope variables
            $scope.credentials = {
                email: '',
                password: ''
            };
            $scope.isLoading = false;
            $scope.errorMessage = '';
            $scope.rememberMe = false;

            // Pre-fill email if we have one stored
            // TODO: This is a security concern - should we really do this?
            var storedEmail = localStorage.getItem('rememberedEmail');
            if (storedEmail) {
                $scope.credentials.email = storedEmail;
                $scope.rememberMe = true;
            }

            /**
             * Handle login form submission
             */
            $scope.doLogin = function() {
                // Reset error
                $scope.errorMessage = '';

                // Basic validation (also handled by form, but double-check)
                if (!$scope.credentials.email || !$scope.credentials.password) {
                    $scope.errorMessage = 'Please enter both email and password.';
                    return;
                }

                $scope.isLoading = true;

                // jQuery button state change (anti-pattern - should use ng-disabled)
                $('#login-btn').prop('disabled', true).html('<i class="fa fa-spinner fa-spin"></i> Signing in...');

                AuthService.login($scope.credentials.email, $scope.credentials.password)
                    .then(function(response) {
                        // Remember email if checkbox is checked
                        if ($scope.rememberMe) {
                            localStorage.setItem('rememberedEmail', $scope.credentials.email);
                        } else {
                            localStorage.removeItem('rememberedEmail');
                        }

                        NotificationService.success('Welcome back, ' + response.user.firstName + '!');
                        $state.go('dashboard');
                    })
                    .catch(function(error) {
                        $scope.errorMessage = error.message || 'An unexpected error occurred.';

                        // Shake the login form using jQuery (anti-pattern)
                        $('.login-card').addClass('shake-animation');
                        setTimeout(function() {
                            $('.login-card').removeClass('shake-animation');
                        }, 600);
                    })
                    .finally(function() {
                        $scope.isLoading = false;
                        // Restore button state with jQuery (anti-pattern)
                        $('#login-btn').prop('disabled', false).html('<i class="fa fa-sign-in"></i> Sign In');
                    });
            };

            // Watch for password length - show strength indicator
            // (unnecessary $watch - anti-pattern)
            $scope.passwordStrength = '';
            $scope.$watch('credentials.password', function(newVal) {
                if (!newVal) {
                    $scope.passwordStrength = '';
                } else if (newVal.length < 6) {
                    $scope.passwordStrength = 'weak';
                } else if (newVal.length < 10) {
                    $scope.passwordStrength = 'medium';
                } else {
                    $scope.passwordStrength = 'strong';
                }
            });

            // Quick login shortcuts for demo
            $scope.quickLogin = function(type) {
                switch(type) {
                    case 'agent':
                        $scope.credentials.email = 'jsmith@kemper.com';
                        $scope.credentials.password = 'password123';
                        break;
                    case 'admin':
                        $scope.credentials.email = 'admin@kemper.com';
                        $scope.credentials.password = 'admin123';
                        break;
                    case 'customer':
                        $scope.credentials.email = 'mgarcia@email.com';
                        $scope.credentials.password = 'customer123';
                        break;
                }
            };

            console.log('[LoginController] Initialized');
        }
    ]);
