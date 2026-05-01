/**
 * Footer Component
 *
 * @author dchen
 * @date 2017-01-15
 */

'use strict';

angular.module('kemperInsurance')
    .component('kemperFooter', {
        templateUrl: 'app/components/footer/footer.template.html',
        controller: ['APP_CONFIG', function(APP_CONFIG) {
            var ctrl = this;
            ctrl.currentYear = new Date().getFullYear();
            ctrl.appVersion = APP_CONFIG.APP_VERSION;
            ctrl.supportPhone = APP_CONFIG.SUPPORT_PHONE;
            ctrl.supportEmail = APP_CONFIG.SUPPORT_EMAIL;
        }]
    });
