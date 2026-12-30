import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { Ms1UserSummaryDto } from '../../user-management/dto/ms1-user-summary.dto';
import { ComplaintStatus } from '../enums/complaint-status.enum';

export class ComplaintResponseDto {
  @ApiProperty({ example: '6758c1a2e4b0f12a34567891' })
  _id: string;

  @ApiProperty({ example: '1d61a4a5-b24b-4ef4-87e6-d9125c60f74c' })
  clientId: string;

  @ApiPropertyOptional({
    example: 'agri-001',
    description: "Identifiant de l'agriculteur associé à la commande",
  })
  agriculteurId?: string;

  @ApiProperty({ example: '42', description: 'Identifiant décimal de la commande MS3' })
  commandeId: string;

  @ApiProperty({ example: 'Produit manquant', minLength: 3, maxLength: 150 })
  sujet: string;

  @ApiProperty({
    example: 'La commande livrée ne contenait pas les tomates prévues.',
    minLength: 10,
    maxLength: 4000,
  })
  description: string;

  @ApiProperty({ enum: ComplaintStatus, example: ComplaintStatus.OPEN })
  statut: ComplaintStatus;

  @ApiProperty({ example: '2026-12-30T10:15:00.000Z' })
  dateCreation: string;

  @ApiProperty({ example: '2026-12-30T10:15:00.000Z' })
  dateModification: string;
}

export class ComplaintWithClientResponseDto extends ComplaintResponseDto {
  @ApiPropertyOptional({
    type: () => Ms1UserSummaryDto,
    nullable: true,
    description: 'Profil résumé du client enrichi depuis MS1 (si includeUsers=true)',
  })
  client?: Ms1UserSummaryDto | null;
}
