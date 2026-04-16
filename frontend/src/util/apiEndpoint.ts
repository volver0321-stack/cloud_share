const BASE_URL = 'http://localhost:8080/api/v1.0';

interface ApiEndpoints {
  FETCH_FILES: string;
  TOGGLE_FILE: (id: string) => string;
  DOWNLOAD_FILE: (id: string) => string;
}

const apiEndpoints: ApiEndpoints = {
  FETCH_FILES: `${BASE_URL}/files/my`,
  TOGGLE_FILE: (id) => `${BASE_URL}/files/${id}/toggle-public`,
  DOWNLOAD_FILE: (id) => `${BASE_URL}/files/download/${id}`,
};

export default apiEndpoints;
export type ApiEndpointKey = keyof typeof apiEndpoints;
