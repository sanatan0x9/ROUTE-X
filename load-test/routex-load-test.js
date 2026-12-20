import http from 'k6/http';
import { check } from 'k6';
import { Trend } from 'k6/metrics';
import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8081';
const routingOverhead = new Trend('routing_overhead_ms');

export const options = {
  scenarios: {
    high_throughput_routing: {
      executor: 'ramping-arrival-rate',
      startRate: 500,
      timeUnit: '1s',
      preAllocatedVUs: 500,
      maxVUs: 1000,
      stages: [
        { target: 2500, duration: '30s' },
        { target: 5000, duration: '60s' },
        { target: 5000, duration: '60s' },
        { target: 0, duration: '20s' },
      ],
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    routing_overhead_ms: ['p(95)<15'],
  },
};

export default function () {
  const payload = JSON.stringify({
    amount: 499.00,
    currency: 'INR',
    paymentMethod: 'UPI',
    strategy: 'INTELLIGENT',
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Idempotency-Key': `k6-rtx-${uuidv4()}`,
      'X-Client-Id': 'k6-routex-bench',
    },
  };

  const res = http.post(`${BASE_URL}/api/v1/route/payments`, payload, params);
  check(res, {
    'status ok or rate limited': (r) => r.status === 200 || r.status === 429,
  });

  if (res.status === 200) {
    try {
      const body = res.json();
      if (body && body.data && typeof body.data.routingOverheadMs === 'number') {
        routingOverhead.add(body.data.routingOverheadMs);
      }
    } catch (_) {}
  }
}
