import { ApiProperty } from '@nestjs/swagger';

export class ComplaintMessageResponseDto {
  @ApiProperty({ example: '6758c1a2e4b0f12a34567892' })
  _id: string;

  @ApiProperty({ example: '6758c1a2e4b0f12a34567891' })
  complaintId: string;

  @ApiProperty({ example: '1d61a4a5-b24b-4ef4-87e6-d9125c60f74c' })
  auteurId: string;

  @ApiProperty({
    example: 'Le colis est arrivé incomplet, pouvez-vous vérifier ?',
    minLength: 1,
    maxLength: 2000,
  })
  contenu: string;

  @ApiProperty({ example: '2026-12-30T10:20:00.000Z' })
  dateEnvoi: string;
}
