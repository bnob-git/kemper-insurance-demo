/**
 * Date Format Filter
 * Formats date strings to display format
 *
 * Usage: {{ dateString | kemperDate }}
 *        {{ dateString | kemperDate:'long' }}
 *        {{ dateString | kemperDate:'short' }}
 *
 * TODO: Should use moment.js or at least a consistent date library
 *       Right now we're doing manual formatting which is fragile.
 *
 * @author dchen
 * @date 2017-03-08
 */

'use strict';

angular.module('kemperInsurance')
    .filter('kemperDate', function() {

        var months = [
            'January', 'February', 'March', 'April', 'May', 'June',
            'July', 'August', 'September', 'October', 'November', 'December'
        ];

        var monthsShort = [
            'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
            'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'
        ];

        return function(input, format) {
            if (!input) {
                return '';
            }

            var date;
            if (input instanceof Date) {
                date = input;
            } else {
                date = new Date(input);
            }

            // Check for invalid date
            if (isNaN(date.getTime())) {
                return input; // return original string if can't parse
            }

            var month = date.getMonth();
            var day = date.getDate();
            var year = date.getFullYear();

            switch (format) {
                case 'long':
                    return months[month] + ' ' + day + ', ' + year;

                case 'short':
                    return monthsShort[month] + ' ' + day + ', ' + year;

                case 'iso':
                    return date.toISOString().split('T')[0];

                default:
                    // MM/DD/YYYY format
                    var mm = (month + 1).toString();
                    var dd = day.toString();
                    if (mm.length < 2) mm = '0' + mm;
                    if (dd.length < 2) dd = '0' + dd;
                    return mm + '/' + dd + '/' + year;
            }
        };
    });
