/**
 * Loading Spinner Directive
 * Shows a loading spinner overlay
 *
 * Usage: <loading-spinner ng-if="isLoading"></loading-spinner>
 *
 * @author jthompson
 * @date 2016-10-18
 */

'use strict';

angular.module('kemperInsurance')
    .directive('loadingSpinner', function() {
        return {
            restrict: 'E',
            template:
                '<div class="loading-spinner-overlay">' +
                '  <div class="loading-spinner-container">' +
                '    <div class="loading-spinner">' +
                '      <i class="fa fa-spinner fa-spin fa-3x"></i>' +
                '    </div>' +
                '    <p class="loading-text">Loading...</p>' +
                '  </div>' +
                '</div>',
            replace: true,
            link: function(scope, element, attrs) {
                // jQuery animation for fade in (anti-pattern)
                $(element).hide().fadeIn(200);

                // Clean up on destroy
                scope.$on('$destroy', function() {
                    $(element).fadeOut(100);
                });
            }
        };
    });
