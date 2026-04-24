// Production Docker builds set this to /api/v1.0 so Nginx can proxy API calls to backend.
const BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1.0';

interface ApiEndpoints {
  FETCH_FILES: string;
  GET_CREDITS: string;
  TOGGLE_FILE: (id: string) => string;
  DOWNLOAD_FILE: (id: string) => string;
  PREVIEW_FILE: (id: string) => string;
  DELETE_FILE: (id: string) => string;
  PUBLIC_FILE: (id: string) => string;
  PUBLIC_DOWNLOAD_FILE: (id: string) => string;
  UPLOAD_FILE: string;
  CREATE_CHECKOUT_SESSION: string;
  PAYMENT_HISTORY: string;
  REGISTER_PROFILE: string;
  DELETE_ACCOUNT: string;

}

const apiEndpoints: ApiEndpoints = {
  FETCH_FILES: `${BASE_URL}/files/my`,
  GET_CREDITS: `${BASE_URL}/users/credits`,
  TOGGLE_FILE: (id) => `${BASE_URL}/files/${id}/toggle-public`,
  DOWNLOAD_FILE: (id) => `${BASE_URL}/files/download/${id}`,
  PREVIEW_FILE: (id) => `${BASE_URL}/files/preview/${id}`,
  DELETE_FILE: (id) => `${BASE_URL}/files/${id}`,
  PUBLIC_FILE: (id) => `${BASE_URL}/files/public/${id}`,
  PUBLIC_DOWNLOAD_FILE: (id) => `${BASE_URL}/files/public/${id}/download`,
  UPLOAD_FILE: `${BASE_URL}/files/upload`,
  CREATE_CHECKOUT_SESSION: `${BASE_URL}/payments/checkout-sessions`,
  PAYMENT_HISTORY: `${BASE_URL}/payments/history`,
  REGISTER_PROFILE: `${BASE_URL}/register`,
  DELETE_ACCOUNT: `${BASE_URL}/account`,
};

export default apiEndpoints;
export type ApiEndpointKey = keyof typeof apiEndpoints;
