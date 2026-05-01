/**
 * Notification Service
 * Shows alerts to the user
 *
 * FIXME: This uses jQuery directly to manipulate the DOM - bad practice in Angular!
 *        Someone should refactor this to use a proper Angular directive/component.
 *        - Sarah, 2018-01-15
 *
 * @author dchen
 * @date 2016-09-03
 */

'use strict';

angular.module('kemperInsurance')
    .factory('NotificationService', ['$rootScope', '$timeout', 'EVENTS', function($rootScope, $timeout, EVENTS) {

        var service = {};

        var _defaultDuration = 5000; // 5 seconds

        /**
         * Show a notification using jQuery DOM manipulation
         * (this is an anti-pattern - should use Angular directives)
         */
        function _showNotification(message, type, duration) {
            var alertClass = 'alert-' + (type || 'info');
            var $area = $('#notification-area');
            var $alert = $('#notification-alert');
            var $message = $('#notification-message');

            // Remove old alert classes
            $alert.removeClass('alert-success alert-info alert-warning alert-danger');
            $alert.addClass(alertClass);
            $message.html(message);

            // jQuery fadeIn (mixing jQuery with Angular - anti-pattern)
            $area.fadeIn(300);

            // Auto-hide after duration
            if (duration !== 0) {
                $timeout(function() {
                    $area.fadeOut(400);
                }, duration || _defaultDuration);
            }
        }

        service.success = function(message, duration) {
            _showNotification(message, 'success', duration);
        };

        service.info = function(message, duration) {
            _showNotification(message, 'info', duration);
        };

        service.warning = function(message, duration) {
            _showNotification(message, 'warning', duration);
        };

        service.error = function(message, duration) {
            _showNotification(message, 'danger', duration || 8000);
        };

        service.clear = function() {
            $('#notification-area').fadeOut(200);
        };

        // Also listen for notification events on $rootScope (another pattern used inconsistently)
        $rootScope.$on(EVENTS.NOTIFICATION_SHOW, function(event, data) {
            _showNotification(data.message, data.type, data.duration);
        });

        return service;
    }]);
