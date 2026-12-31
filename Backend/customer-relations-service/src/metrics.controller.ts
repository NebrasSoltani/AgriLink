import { Controller, Get, Header } from '@nestjs/common';
import { ApiExcludeController } from '@nestjs/swagger';
import { renderHttpMetrics } from './metrics.middleware';

@ApiExcludeController()
@Controller('metrics')
export class MetricsController {
  @Get()
  @Header('Content-Type', 'text/plain; version=0.0.4; charset=utf-8')
  getMetrics(): string {
    const memory = process.memoryUsage();
    const cpu = process.cpuUsage();
    const uptime = process.uptime();
    const appName = 'customer-relations-service';
    const labels = `application="${appName}"`;

    const lines = [
      '# HELP agrilink_service_up Indicates whether the service is up.',
      '# TYPE agrilink_service_up gauge',
      `agrilink_service_up{${labels}} 1`,
      '# HELP process_uptime_seconds Process uptime in seconds.',
      '# TYPE process_uptime_seconds gauge',
      `process_uptime_seconds{${labels}} ${uptime.toFixed(3)}`,
      '# HELP nodejs_resident_memory_bytes Resident set size memory in bytes.',
      '# TYPE nodejs_resident_memory_bytes gauge',
      `nodejs_resident_memory_bytes{${labels}} ${memory.rss}`,
      '# HELP nodejs_heap_size_total_bytes Total V8 heap size in bytes.',
      '# TYPE nodejs_heap_size_total_bytes gauge',
      `nodejs_heap_size_total_bytes{${labels}} ${memory.heapTotal}`,
      '# HELP nodejs_heap_size_used_bytes Used V8 heap size in bytes.',
      '# TYPE nodejs_heap_size_used_bytes gauge',
      `nodejs_heap_size_used_bytes{${labels}} ${memory.heapUsed}`,
      '# HELP nodejs_external_memory_bytes External memory in bytes.',
      '# TYPE nodejs_external_memory_bytes gauge',
      `nodejs_external_memory_bytes{${labels}} ${memory.external}`,
      '# HELP process_cpu_user_seconds_total Total user CPU time spent in seconds.',
      '# TYPE process_cpu_user_seconds_total counter',
      `process_cpu_user_seconds_total{${labels}} ${(cpu.user / 1e6).toFixed(6)}`,
      '# HELP process_cpu_system_seconds_total Total system CPU time spent in seconds.',
      '# TYPE process_cpu_system_seconds_total counter',
      `process_cpu_system_seconds_total{${labels}} ${(cpu.system / 1e6).toFixed(6)}`,
      ...renderHttpMetrics(appName),
      '',
    ];

    return lines.join('\n');
  }
}
