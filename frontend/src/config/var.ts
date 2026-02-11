import { environment } from '../environments/environment';

/**
 * API Configuration Constants
 */

// Base URL from environment
export const BASE_URL = environment.url;

export const API_URL = BASE_URL + '/api';

export const ORDERS_ENDPOINT = API_URL + '/orders';
export const PRODUCTS_ENDPOINT = API_URL + '/products';
