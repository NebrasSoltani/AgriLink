import { Controller, Get } from '@nestjs/common';
import { ApiOkResponse, ApiOperation, ApiTags } from '@nestjs/swagger';

@ApiTags('health')
@Controller('health')
export class HealthController {
  @Get()
  @ApiOperation({
    summary: 'Vérifier l’état de santé de MS7',
    description: 'Endpoint public (accessible sans jeton Bearer via la Gateway).',
  })
  @ApiOkResponse({
    description: 'Service opérationnel',
    schema: {
      type: 'object',
      properties: {
        status: { type: 'string', example: 'UP' },
        service: { type: 'string', example: 'customer-relations-service' },
      },
    },
  })
  health() {
    return { status: 'UP', service: 'customer-relations-service' };
  }
}
