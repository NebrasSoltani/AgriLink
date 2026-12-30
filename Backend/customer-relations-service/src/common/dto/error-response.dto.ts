import { ApiProperty } from '@nestjs/swagger';

export class ErrorResponseDto {
  @ApiProperty({ example: 400, description: 'Code HTTP de la réponse' })
  statusCode: number;

  @ApiProperty({ example: 'Bad Request', description: 'Type d’erreur HTTP' })
  error: string;

  @ApiProperty({
    oneOf: [
      { type: 'string', example: 'Identifiant invalide' },
      {
        type: 'array',
        items: { type: 'string' },
        example: ['La note minimale est 1'],
      },
    ],
    description: 'Message ou liste de messages d’erreur',
  })
  message: string | string[];

  @ApiProperty({
    example: '/api/ms7/reviews',
    description: 'Chemin de la requête ayant provoqué l’erreur',
  })
  path: string;

  @ApiProperty({
    example: '2026-12-30T12:00:00.000Z',
    description: 'Horodatage ISO 8601 de l’erreur',
  })
  timestamp: string;
}
