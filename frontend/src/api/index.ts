import { setupInterceptors } from './interceptors';

setupInterceptors();

export { api, BASE_URL, LOGOUT_EVENT } from './config';
export { errorMessage } from './errors';
export { tokens } from './tokens';