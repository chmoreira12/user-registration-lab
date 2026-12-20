import http from 'k6/http';
import { check, sleep } from 'k6';
import { fail } from 'k6';

const base = (__ENV.LAB_URL || 'http://127.0.0.1:8088') + '/api/v1';
const json = { headers: { 'Content-Type': 'application/json' } };

export const options = {
  vus: 3,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    'http_req_duration{operation:profile}': ['p(95)<500'],
    checks: ['rate>0.99'],
  },
};

export function setup() {
  const suffix = Date.now() + '-' + Math.floor(Math.random() * 100000);
  const credentials = { email: 'load-' + suffix + '@example.com', password: 'local-' + suffix };
  const account = http.post(base + '/auth/register', JSON.stringify({ ...credentials, name: 'Teste local' }), json);
  if (account.status !== 201) fail('Não foi possível cadastrar a conta de teste.');
  const login = http.post(base + '/auth/login', JSON.stringify(credentials), json);
  if (login.status !== 200) fail('Login de teste falhou.');
  return { token: login.json('accessToken'), id: account.json('id') };
}

export default function (session) {
  const response = http.get(base + '/users/me', {
    headers: { Authorization: 'Bearer ' + session.token },
    tags: { operation: 'profile' },
  });
  check(response, { 'perfil correto': r => r.status === 200 && r.json('id') === session.id });
  sleep(0.5);
}
