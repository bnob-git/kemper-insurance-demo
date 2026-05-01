/**
 * Navbar Component
 *
 * NOTE: This was converted from a directive to a component in 2018
 *       but it still accesses $rootScope directly (anti-pattern)
 *
 * @author jthompson
 * @date 2016-08-14
 * Updated: 2018-04-10 - converted to component
 */

'use strict';

angular.module('kemperInsurance')
    .component('kemperNavbar', {
        templateUrl: 'app/components/navbar/navbar.template.html',
        controller: ['$rootScope', '$state', 'EVENTS', function($rootScope, $state, EVENTS) {
            var ctrl = this;

            // But we also use $rootScope in the template (inconsistent pattern)
            ctrl.$rootScope = $rootScope;
            ctrl.$state = $state;

            ctrl.isCollapsed = true;

            ctrl.logout = function() {
                // Broadcast logout event (anti-pattern: using $rootScope events)
                $rootScope.$broadcast(EVENTS.USER_LOGOUT);
            };

            ctrl.toggleNav = function() {
                ctrl.isCollapsed = !ctrl.isCollapsed;

                // jQuery toggle (anti-pattern - should use ng-class or ng-show)
                if (ctrl.isCollapsed) {
                    $('.navbar-collapse').slideUp(200);
                } else {
                    $('.navbar-collapse').slideDown(200);
                }
            };

            ctrl.isActive = function(stateName) {
                return $state.includes(stateName);
            };

            // Listen for route changes to collapse mobile nav
            $rootScope.$on('$stateChangeSuccess', function() {
                ctrl.isCollapsed = true;
                $('.navbar-collapse').slideUp(200);
            });
        }]
    });
