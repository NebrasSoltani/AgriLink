import { Injectable, NestMiddleware } from '@nestjs/common';
import type { NextFunction, Request, Response } from 'express';

export interface HttpMetricKey {
  method: string;
  route: string;
  status: string;
}

const REQUEST_COUNTS = new Map<string, { key: HttpMetricKey; value: number }>();
const DURATION_SUM = new Map<string, { method: string; route: string; value: number }>();
const DURATION_COUNT = new Map<string, { method: string; route: string; value: number }>();
const DURATION_BUCKETS = new Map<string, { method: string; route: string; le: string; value: number }>();

const BUCKET_BOUNDS = [0.005, 0.01, 0.025, 0.05, 0.1, 0.25, 0.5, 1, 2, 5, 10];

function normalizeRoute(req: Request): string {
  const base = req.baseUrl || '';
  const path = req.route?.path
    ? `${base}${req.route.path}`
    : (req.originalUrl || req.url || '/').split('?')[0];

  // Avoid high cardinality by normalizing Mongo ObjectIds and numeric IDs
  return path
    .replace(/\/[0-9a-fA-F]{24}(?=\/|$)/g, '/:id')
    .replace(/\/[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}(?=\/|$)/g, '/:uuid')
    .replace(/\/\d+(?=\/|$)/g, '/:num');
}

function escapeLabel(value: string): string {
  return value.replace(/\\/g, '\\\\').replace(/"/g, '\\"').replace(/\n/g, '\\n');
}

export function renderHttpMetrics(applicationLabel: string): string[] {
  const lines: string[] = [];

  lines.push(
    '# HELP http_requests_total Total number of HTTP requests handled by the service.',
    '# TYPE http_requests_total counter',
  );
  for (const { key, value } of REQUEST_COUNTS.values()) {
    lines.push(
      `http_requests_total{application="${applicationLabel}",method="${escapeLabel(key.method)}",route="${escapeLabel(key.route)}",status="${escapeLabel(key.status)}"} ${value}`,
    );
  }

  lines.push(
    '# HELP http_request_duration_seconds HTTP request duration in seconds.',
    '# TYPE http_request_duration_seconds histogram',
  );
  for (const { method, route, le, value } of DURATION_BUCKETS.values()) {
    lines.push(
      `http_request_duration_seconds_bucket{application="${applicationLabel}",method="${escapeLabel(method)}",route="${escapeLabel(route)}",le="${le}"} ${value}`,
    );
  }
  for (const { method, route, value } of DURATION_SUM.values()) {
    lines.push(
      `http_request_duration_seconds_sum{application="${applicationLabel}",method="${escapeLabel(method)}",route="${escapeLabel(route)}"} ${value.toFixed(6)}`,
    );
  }
  for (const { method, route, value } of DURATION_COUNT.values()) {
    lines.push(
      `http_request_duration_seconds_count{application="${applicationLabel}",method="${escapeLabel(method)}",route="${escapeLabel(route)}"} ${value}`,
    );
  }

  return lines;
}

@Injectable()
export class MetricsMiddleware implements NestMiddleware {
  use(req: Request, res: Response, next: NextFunction): void {
    const start = process.hrtime.bigint();
    const method = (req.method || 'GET').toUpperCase();

    res.on('finish', () => {
      const route = normalizeRoute(req);
      // Do not pollute business metrics with Prometheus self-scrapes
      if (route === '/api/ms7/metrics' || route === '/metrics') {
        return;
      }

      const elapsedSeconds = Number(process.hrtime.bigint() - start) / 1e9;
      const status = String(res.statusCode || 200);

      const reqKey = `${method}|${route}|${status}`;
      const existingReq = REQUEST_COUNTS.get(reqKey);
      if (existingReq) {
        existingReq.value += 1;
      } else {
        REQUEST_COUNTS.set(reqKey, { key: { method, route, status }, value: 1 });
      }

      const durKey = `${method}|${route}`;
      const existingSum = DURATION_SUM.get(durKey);
      if (existingSum) {
        existingSum.value += elapsedSeconds;
      } else {
        DURATION_SUM.set(durKey, { method, route, value: elapsedSeconds });
      }

      const existingCount = DURATION_COUNT.get(durKey);
      if (existingCount) {
        existingCount.value += 1;
      } else {
        DURATION_COUNT.set(durKey, { method, route, value: 1 });
      }

      for (const bound of BUCKET_BOUNDS) {
        const le = String(bound);
        const bucketKey = `${durKey}|${le}`;
        const existingBucket = DURATION_BUCKETS.get(bucketKey);
        const inc = elapsedSeconds <= bound ? 1 : 0;
        if (existingBucket) {
          existingBucket.value += inc;
        } else {
          DURATION_BUCKETS.set(bucketKey, { method, route, le, value: inc });
        }
      }
      const infKey = `${durKey}|+Inf`;
      const existingInf = DURATION_BUCKETS.get(infKey);
      if (existingInf) {
        existingInf.value += 1;
      } else {
        DURATION_BUCKETS.set(infKey, { method, route, le: '+Inf', value: 1 });
      }
    });

    next();
  }
}
