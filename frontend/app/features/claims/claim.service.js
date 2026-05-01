/**
 * Claim Service
 * Manages insurance claim operations
 *
 * @author dchen
 * @date 2016-10-15
 * Updated: 2018-03-20 - added claim submission
 */

'use strict';

angular.module('kemperInsurance')
    .factory('ClaimService', ['$q', '$timeout', '$rootScope', 'EVENTS', function($q, $timeout, $rootScope, EVENTS) {

        var service = {};

        // Mock claim data
        var _mockClaims = [
            {
                id: 'CLM001',
                claimNumber: 'CLM-2024-001',
                policyNumber: 'KP-2024-001',
                policyType: 'Auto',
                claimantName: 'John Smith',
                dateOfLoss: '2024-01-10',
                dateReported: '2024-01-11',
                description: 'Rear-end collision at intersection of Main St and Oak Ave. Other driver ran red light. Police report #2024-0145 filed. Minor bumper damage and trunk dent.',
                status: 'InReview',
                amount: 4250.00,
                deductible: 500,
                adjusterName: 'Patricia Williams',
                adjusterPhone: '(312) 555-0188',
                adjusterEmail: 'pwilliams@kemper.com',
                location: 'Springfield, IL',
                injuriesReported: false,
                policeReportFiled: true,
                estimatedRepairTime: '5-7 business days',
                notes: 'Awaiting body shop estimate. Photos uploaded 1/12.',
                lastUpdated: '2024-01-14T09:15:00Z'
            },
            {
                id: 'CLM002',
                claimNumber: 'CLM-2024-002',
                policyNumber: 'KP-2024-002',
                policyType: 'Home',
                claimantName: 'John Smith',
                dateOfLoss: '2024-01-05',
                dateReported: '2024-01-05',
                description: 'Water damage in basement due to burst pipe during cold snap. Approx 200 sq ft of flooring damaged, drywall damage on two walls.',
                status: 'Open',
                amount: 8750.00,
                deductible: 1000,
                adjusterName: 'Robert Martinez',
                adjusterPhone: '(312) 555-0199',
                adjusterEmail: 'rmartinez@kemper.com',
                location: '742 Evergreen Terrace, Springfield, IL',
                injuriesReported: false,
                policeReportFiled: false,
                estimatedRepairTime: '2-3 weeks',
                notes: 'Plumber invoice received. Restoration company scheduled for 1/20.',
                lastUpdated: '2024-01-12T14:30:00Z'
            },
            {
                id: 'CLM003',
                claimNumber: 'CLM-2023-003',
                policyNumber: 'KP-2023-003',
                policyType: 'Auto',
                claimantName: 'Maria Garcia',
                dateOfLoss: '2023-11-15',
                dateReported: '2023-11-16',
                description: 'Windshield cracked by road debris on I-55 South. No other damage to vehicle.',
                status: 'Settled',
                amount: 650.00,
                deductible: 100,
                adjusterName: 'Patricia Williams',
                adjusterPhone: '(312) 555-0188',
                adjusterEmail: 'pwilliams@kemper.com',
                location: 'I-55 Southbound, IL',
                injuriesReported: false,
                policeReportFiled: false,
                estimatedRepairTime: 'Same day',
                notes: 'Windshield replaced at Safelite 11/20. Payment issued 11/28.',
                lastUpdated: '2023-11-28T16:00:00Z'
            },
            {
                id: 'CLM004',
                claimNumber: 'CLM-2023-004',
                policyNumber: 'KP-2023-004',
                policyType: 'Commercial',
                claimantName: 'Robert Chen',
                dateOfLoss: '2023-09-22',
                dateReported: '2023-09-23',
                description: 'Kitchen fire caused by grease buildup in exhaust hood. Fire department responded. Kitchen equipment damaged, smoke damage throughout dining area.',
                status: 'Settled',
                amount: 45000.00,
                deductible: 2500,
                adjusterName: 'Michael Torres',
                adjusterPhone: '(312) 555-0177',
                adjusterEmail: 'mtorres@kemper.com',
                location: "1200 Business Park Dr, Chicago, IL",
                injuriesReported: false,
                policeReportFiled: true,
                estimatedRepairTime: '6-8 weeks',
                notes: 'Full restoration completed 11/15. Business interruption claim of $12,000 included. Final payment issued 12/01.',
                lastUpdated: '2023-12-01T10:00:00Z'
            },
            {
                id: 'CLM005',
                claimNumber: 'CLM-2024-005',
                policyNumber: 'KP-2024-008',
                policyType: 'Auto',
                claimantName: 'Emily Davis',
                dateOfLoss: '2024-01-18',
                dateReported: '2024-01-18',
                description: 'Hit a deer on Route 66 heading west. Front bumper, hood, and left headlight damaged. Vehicle towed to dealer.',
                status: 'Open',
                amount: 3200.00,
                deductible: 1000,
                adjusterName: null,
                adjusterPhone: null,
                adjusterEmail: null,
                location: 'Route 66, Pontiac, IL',
                injuriesReported: false,
                policeReportFiled: true,
                estimatedRepairTime: 'TBD',
                notes: 'Claim received. Pending adjuster assignment.',
                lastUpdated: '2024-01-18T15:45:00Z'
            }
        ];

        // Keep a counter for new claims
        var _nextClaimId = 6;

        /**
         * Get all claims
         * @returns {Promise<Array>}
         */
        service.getAllClaims = function() {
            var deferred = $q.defer();

            $timeout(function() {
                deferred.resolve(angular.copy(_mockClaims));
            }, 500);

            return deferred.promise;
        };

        /**
         * Get a single claim by ID
         * @param {string} claimId
         * @returns {Promise<Object>}
         */
        service.getClaimById = function(claimId) {
            var deferred = $q.defer();

            $timeout(function() {
                var claim = null;
                for (var i = 0; i < _mockClaims.length; i++) {
                    if (_mockClaims[i].id === claimId) {
                        claim = angular.copy(_mockClaims[i]);
                        break;
                    }
                }

                if (claim) {
                    deferred.resolve(claim);
                } else {
                    deferred.reject({ message: 'Claim not found', code: 'NOT_FOUND' });
                }
            }, 400);

            return deferred.promise;
        };

        /**
         * Get claims for a specific policy
         * @param {string} policyNumber
         * @returns {Promise<Array>}
         */
        service.getClaimsByPolicy = function(policyNumber) {
            var deferred = $q.defer();

            $timeout(function() {
                var filtered = _mockClaims.filter(function(c) {
                    return c.policyNumber === policyNumber;
                });
                deferred.resolve(angular.copy(filtered));
            }, 300);

            return deferred.promise;
        };

        /**
         * Submit a new claim
         * @param {Object} claimData
         * @returns {Promise<Object>}
         */
        service.submitClaim = function(claimData) {
            var deferred = $q.defer();

            $timeout(function() {
                // Generate claim number
                var year = new Date().getFullYear();
                var claimNumber = 'CLM-' + year + '-' + String(_nextClaimId).padStart(3, '0');

                var newClaim = {
                    id: 'CLM' + String(_nextClaimId).padStart(3, '0'),
                    claimNumber: claimNumber,
                    policyNumber: claimData.policyNumber,
                    policyType: claimData.policyType || 'Unknown',
                    claimantName: claimData.claimantName,
                    dateOfLoss: claimData.dateOfLoss,
                    dateReported: new Date().toISOString().split('T')[0],
                    description: claimData.description,
                    status: 'Open',
                    amount: parseFloat(claimData.estimatedAmount) || 0,
                    deductible: 0,
                    adjusterName: null,
                    adjusterPhone: null,
                    adjusterEmail: null,
                    location: claimData.location || '',
                    injuriesReported: claimData.injuriesReported || false,
                    policeReportFiled: claimData.policeReportFiled || false,
                    estimatedRepairTime: 'TBD',
                    notes: 'New claim submitted via portal.',
                    lastUpdated: new Date().toISOString()
                };

                // Add to mock data
                _mockClaims.push(newClaim);
                _nextClaimId++;

                // Broadcast event (anti-pattern)
                $rootScope.$broadcast(EVENTS.CLAIM_SUBMITTED, newClaim);

                deferred.resolve(newClaim);
            }, 1000); // Simulate processing time

            return deferred.promise;
        };

        /**
         * Get claims by status
         * @param {string} status
         * @returns {Promise<Array>}
         */
        service.getClaimsByStatus = function(status) {
            var deferred = $q.defer();

            $timeout(function() {
                var filtered = _mockClaims.filter(function(c) {
                    return c.status === status;
                });
                deferred.resolve(angular.copy(filtered));
            }, 300);

            return deferred.promise;
        };

        return service;
    }]);
