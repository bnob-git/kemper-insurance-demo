/**
 * Form Field Directive
 * Wraps a form field with label and validation messages
 *
 * Usage:
 *   <form-field label="Email" field="loginForm.email" required="true">
 *     <input type="email" name="email" ng-model="email" class="form-control" />
 *   </form-field>
 *
 * NOTE: This directive uses transclude which makes it harder to migrate
 *
 * @author mrodriguez
 * @date 2017-06-22
 */

'use strict';

angular.module('kemperInsurance')
    .directive('formField', function() {
        return {
            restrict: 'E',
            transclude: true,
            scope: {
                label: '@',
                field: '=',
                required: '='
            },
            template:
                '<div class="form-group" ng-class="{\'has-error\': field.$invalid && field.$touched, \'has-success\': field.$valid && field.$touched}">' +
                '  <label class="control-label">' +
                '    {{ label }}' +
                '    <span ng-if="required" class="text-danger">*</span>' +
                '  </label>' +
                '  <div ng-transclude></div>' +
                '  <div ng-if="field.$invalid && field.$touched" class="help-block">' +
                '    <small ng-if="field.$error.required">{{ label }} is required.</small>' +
                '    <small ng-if="field.$error.email">Please enter a valid email address.</small>' +
                '    <small ng-if="field.$error.minlength">{{ label }} is too short.</small>' +
                '    <small ng-if="field.$error.maxlength">{{ label }} is too long.</small>' +
                '    <small ng-if="field.$error.pattern">{{ label }} format is invalid.</small>' +
                '  </div>' +
                '</div>',
            replace: true,
            link: function(scope, element, attrs) {
                // Add Bootstrap asterisk styling via jQuery (anti-pattern)
                if (scope.required) {
                    $(element).find('label').addClass('required-field');
                }

                // Watch for changes to add animation
                // This deep watch is unnecessary and a performance anti-pattern
                scope.$watch('field.$valid', function(newVal, oldVal) {
                    if (newVal !== oldVal) {
                        if (newVal) {
                            $(element).find('.form-control').addClass('field-valid-animation');
                            setTimeout(function() {
                                $(element).find('.form-control').removeClass('field-valid-animation');
                            }, 500);
                        }
                    }
                });
            }
        };
    });
