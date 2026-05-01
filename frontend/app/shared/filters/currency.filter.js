/**
 * Custom Currency Filter
 * Formats numbers as USD currency strings
 *
 * Usage: {{ amount | kemperCurrency }}
 *        {{ amount | kemperCurrency:true }}  (with cents)
 *
 * NOTE: We made a custom one because the built-in currency filter
 *       wasn't formatting negative amounts the way accounting wanted.
 *
 * @author mrodriguez
 * @date 2017-02-14
 */

'use strict';

angular.module('kemperInsurance')
    .filter('kemperCurrency', function() {
        return function(input, showCents) {
            if (input === null || input === undefined || isNaN(input)) {
                return '$0.00';
            }

            var num = parseFloat(input);
            var isNegative = num < 0;
            num = Math.abs(num);

            // Default to showing cents
            if (showCents === undefined) {
                showCents = true;
            }

            var formatted;
            if (showCents) {
                formatted = num.toFixed(2);
            } else {
                formatted = Math.round(num).toString();
            }

            // Add thousand separators
            var parts = formatted.split('.');
            parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',');
            formatted = parts.join('.');

            // Accounting format for negatives: ($1,234.56)
            if (isNegative) {
                return '($' + formatted + ')';
            }

            return '$' + formatted;
        };
    });
