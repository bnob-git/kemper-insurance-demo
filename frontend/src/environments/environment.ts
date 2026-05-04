import { AppConfig } from '../app/core/constants/app.constants';

export const environment = {
  production: false,
  appConfig: {
    APP_NAME: 'Kemper Insurance Portal',
    APP_VERSION: '2.4.1',
    API_BASE_URL: 'https://api.kemper-insurance.com/v1',
    API_TIMEOUT: 30000,
    DATE_FORMAT: 'MM/DD/YYYY',
    CURRENCY_SYMBOL: '$',
    ITEMS_PER_PAGE: 10,
    MAX_FILE_SIZE: 5242880,
    SESSION_TIMEOUT: 1800000,
    SUPPORT_PHONE: '1-800-KEMPER1',
    SUPPORT_EMAIL: 'support@kemper-insurance.com',
  } satisfies AppConfig,
};
