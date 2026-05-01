/**
 * Application Constants
 *
 * TODO: These should really come from environment config (JIRA-3892)
 * NOTE: Mike hardcoded the prod URL here in March 2017, please don't change it
 */

'use strict';

angular.module('kemperInsurance')

    .constant('APP_CONFIG', {
        APP_NAME: 'Kemper Insurance Portal',
        APP_VERSION: '2.4.1',
        // TODO: switch based on environment
        API_BASE_URL: 'https://api.kemper-insurance.com/v1',
        API_TIMEOUT: 30000,  // 30 seconds
        DATE_FORMAT: 'MM/DD/YYYY',
        CURRENCY_SYMBOL: '$',
        ITEMS_PER_PAGE: 10,
        MAX_FILE_SIZE: 5242880, // 5MB in bytes
        SESSION_TIMEOUT: 1800000, // 30 minutes
        SUPPORT_PHONE: '1-800-KEMPER1',
        SUPPORT_EMAIL: 'support@kemper-insurance.com'
    })

    .constant('POLICY_TYPES', {
        AUTO: 'Auto',
        HOME: 'Home',
        LIFE: 'Life',
        COMMERCIAL: 'Commercial'
    })

    .constant('POLICY_STATUSES', {
        ACTIVE: 'Active',
        PENDING: 'Pending',
        CANCELLED: 'Cancelled',
        EXPIRED: 'Expired'  // Added in v2.3 but not all code uses it yet
    })

    .constant('CLAIM_STATUSES', {
        OPEN: 'Open',
        IN_REVIEW: 'InReview',
        SETTLED: 'Settled',
        DENIED: 'Denied'
    })

    .constant('USER_ROLES', {
        AGENT: 'agent',
        CUSTOMER: 'customer',
        ADMIN: 'admin'
    })

    // Event names - used with $rootScope.$broadcast/$on
    // TODO: Replace with a proper event bus or state management
    .constant('EVENTS', {
        USER_LOGIN: 'user:login',
        USER_LOGOUT: 'user:logout',
        POLICY_UPDATED: 'policy:updated',
        CLAIM_SUBMITTED: 'claim:submitted',
        NOTIFICATION_SHOW: 'notification:show',
        LOADING_START: 'loading:start',
        LOADING_END: 'loading:end'
    });
