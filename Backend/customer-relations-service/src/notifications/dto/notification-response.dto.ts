import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';

export class NotificationResponseDto {
  @ApiProperty({ example: '6758c1a2e4b0f12a34567893' })
  _id: string;

  @ApiProperty({ example: 'agri-001' })
  agriculteurId: string;

  @ApiProperty({ example: '6758c1a2e4b0f12a34567890' })
  reviewId: string;

  @ApiProperty({ example: '42' })
  commandeId: string;

  @ApiProperty({ example: '1d61a4a5-b24b-4ef4-87e6-d9125c60f74c' })
  clientId: string;

  @ApiProperty({ example: 5, minimum: 1, maximum: 5 })
  note: number;

  @ApiPropertyOptional({ example: 'Livraison soignée et produits frais.' })
  commentaire?: string;

  @ApiProperty({ example: 'Vous avez reçu un nouvel avis (5/5) sur la commande 42.' })
  message: string;

  @ApiProperty({ example: false })
  lu: boolean;

  @ApiProperty({ example: '2026-12-30T10:15:00.000Z' })
  dateCreation: string;
}

export class MarkAllNotificationsReadResponseDto {
  @ApiProperty({
    example: 3,
    description: 'Nombre de notifications marquées comme lues',
  })
  modifiedCount: number;
}
