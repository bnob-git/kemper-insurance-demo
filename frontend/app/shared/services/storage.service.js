/**
 * Storage Service
 * Wraps localStorage with JSON parse/stringify
 *
 * NOTE: This was written before we knew about ngStorage.
 *       At this point it's used everywhere so we can't easily swap it out.
 *
 * @author mrodriguez
 * @date 2016-05-20
 */

'use strict';

angular.module('kemperInsurance')
    .factory('StorageService', [function() {

        // Private reference to window.localStorage
        var _storage = window.localStorage;

        var service = {};

        /**
         * Get a string value from localStorage
         */
        service.get = function(key) {
            try {
                return _storage.getItem(key);
            } catch (e) {
                console.warn('[StorageService] Error reading key:', key, e);
                return null;
            }
        };

        /**
         * Get a parsed JSON object from localStorage
         */
        service.getObject = function(key) {
            try {
                var val = _storage.getItem(key);
                return val ? JSON.parse(val) : null;
            } catch (e) {
                console.warn('[StorageService] Error parsing key:', key, e);
                return null;
            }
        };

        /**
         * Set a value (auto-stringify objects)
         */
        service.set = function(key, value) {
            try {
                if (typeof value === 'object') {
                    _storage.setItem(key, JSON.stringify(value));
                } else {
                    _storage.setItem(key, value);
                }
            } catch (e) {
                console.error('[StorageService] Error setting key:', key, e);
            }
        };

        /**
         * Remove a key
         */
        service.remove = function(key) {
            _storage.removeItem(key);
        };

        /**
         * Clear all stored data
         * WARNING: this clears EVERYTHING in localStorage for this domain
         */
        service.clearAll = function() {
            _storage.clear();
        };

        // TODO: add sessionStorage support (JIRA-2156)
        // TODO: add expiration/TTL support

        return service;
    }]);
