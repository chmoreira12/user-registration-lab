import http from 'k6/http';
import { check } from 'k6';

export const options = {
  vus: 1,
  iterations: 1,
  thresholds: { checks: ['rate==1'], http_req_failed: ['rate==0'] },
};

export default function () {
  const url = (__ENV.LAB_URL || 'http://127.0.0.1:8088') + '/api/v1/auth/register';
  const data = JSON.stringify({
    name: 'Concorrência',
    email: 'pair-' + Date.now() + '@example.com',
    password: 'teste-local-123',
  });
  const params = {
    headers: { 'Content-Type': 'application/json' },
    responseCallback: http.expectedStatuses(201, 409),
  };
  const pair = http.batch([
    ['POST', url, data, params],
    ['POST', url, data, params],
  ]);
  check(pair, {
    'um cadastro e um conflito': results => results.map(r => r.status).sort().join(',') === '201,409',
  });
}
