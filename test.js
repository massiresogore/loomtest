import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';

const responseTime = new Trend('response_time');
const errorRate = new Rate('error_rate');

export const options = {
  scenarios: {s
    load_test: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '10s', target: 100 },   // montée à 100 users
        { duration: '20s', target: 500 },   // montée à 500 users
        { duration: '20s', target: 1000 },  // montée à 1000 users
        { duration: '10s', target: 0 },     // descente
      ],
    },
  },
  thresholds: {
    http_req_duration: ['p(95)<5000'],
    error_rate: ['rate<0.1'],
  },
};

const BASE_URL = 'http://localhost:8080';

export default function () {
  //const res = http.get(`${BASE_URL}/mvc`); //Jdbc
    const res = http.get(`${BASE_URL}/reactive`);


  check(res, {
    'status 200': (r) => r.status === 200,
  });

  responseTime.add(res.timings.duration);
  errorRate.add(res.status !== 200);
}