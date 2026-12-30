import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { Ms1UserSummaryDto } from '../../user-management/dto/ms1-user-summary.dto';

export class ReviewResponseDto {
  @ApiProperty({ example: '6758c1a2e4b0f12a34567890' })
  _id: string;

  @ApiProperty({ example: '1d61a4a5-b24b-4ef4-87e6-d9125c60f74c' })
  clientId: string;

  @ApiProperty({ example: 'agri-001' })
  agriculteurId: string;

  @ApiProperty({ example: '42', description: 'Identifiant décimal de la commande MS3' })
  commandeId: string;

  @ApiProperty({ example: 5, minimum: 1, maximum: 5 })
  note: number;

  @ApiPropertyOptional({
    example: 'Livraison soignée et produits frais.',
    maxLength: 1000,
  })
  commentaire?: string;

  @ApiProperty({ example: '2026-12-30T10:15:00.000Z' })
  dateCreation: string;

  @ApiProperty({ example: '2026-12-30T10:15:00.000Z' })
  dateModification: string;
}

export class ReviewWithUsersResponseDto extends ReviewResponseDto {
  @ApiPropertyOptional({
    type: () => Ms1UserSummaryDto,
    nullable: true,
    description: 'Profil résumé du client enrichi depuis MS1 (si includeUsers=true)',
  })
  client?: Ms1UserSummaryDto | null;

  @ApiPropertyOptional({
    type: () => Ms1UserSummaryDto,
    nullable: true,
    description:
      "Profil résumé de l'agriculteur enrichi depuis MS1 (si includeUsers=true)",
  })
  agriculteur?: Ms1UserSummaryDto | null;
}

export class FarmerRatingAverageDto {
  @ApiProperty({ example: 'agri-001' })
  agriculteurId: string;

  @ApiProperty({ example: 4.5 })
  moyenne: number;

  @ApiProperty({ example: 2 })
  nombreAvis: number;
}
