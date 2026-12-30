import {
  Body,
  Controller,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  Post,
  UseGuards,
} from '@nestjs/common';
import {
  ApiBadRequestResponse,
  ApiBearerAuth,
  ApiCreatedResponse,
  ApiForbiddenResponse,
  ApiNotFoundResponse,
  ApiOkResponse,
  ApiOperation,
  ApiParam,
  ApiServiceUnavailableResponse,
  ApiTags,
  ApiUnauthorizedResponse,
} from '@nestjs/swagger';
import { CurrentUser } from '../common/decorators/current-user.decorator';
import { Roles } from '../common/decorators/roles.decorator';
import { ErrorResponseDto } from '../common/dto/error-response.dto';
import { UtilisateurReferenceDto } from '../common/dto/references/utilisateur-reference.dto';
import { UserRole } from '../common/enums/user-role.enum';
import { RolesGuard } from '../common/guards/roles.guard';
import { UtilisateurGuard } from '../common/guards/utilisateur.guard';
import { ParseObjectIdPipe } from '../common/pipes/parse-object-id.pipe';
import { ComplaintMessagesService } from './complaint-messages.service';
import { ComplaintMessageResponseDto } from './dto/complaint-message-response.dto';
import { CreateComplaintMessageDto } from './dto/create-complaint-message.dto';

@ApiTags('complaint-messages')
@ApiBearerAuth('bearer')
@UseGuards(UtilisateurGuard, RolesGuard)
@Controller('complaints/:complaintId/messages')
export class ComplaintMessagesController {
  constructor(
    private readonly complaintMessagesService: ComplaintMessagesService,
  ) {}

  @Post()
  @HttpCode(HttpStatus.CREATED)
  @Roles(UserRole.CLIENT, UserRole.ADMIN, UserRole.AGRICULTEUR)
  @ApiOperation({
    summary: 'Ajouter un message à une réclamation',
    description:
      "Accessible au client auteur, à l'agriculteur concerné et à l'ADMIN tant que la réclamation n'est pas clôturée.",
  })
  @ApiParam({
    name: 'complaintId',
    description: 'Identifiant MongoDB (ObjectId) de la réclamation',
    example: '6758c1a2e4b0f12a34567891',
  })
  @ApiCreatedResponse({
    description: 'Message ajouté',
    type: ComplaintMessageResponseDto,
  })
  @ApiBadRequestResponse({
    description: 'Identifiant ou contenu invalide, ou réclamation clôturée',
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Accès non autorisé à cette réclamation',
    type: ErrorResponseDto,
  })
  @ApiNotFoundResponse({
    description: 'Réclamation introuvable',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  ajouterMessage(
    @Param('complaintId', ParseObjectIdPipe) complaintId: string,
    @Body() dto: CreateComplaintMessageDto,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.complaintMessagesService.ajouterMessage(
      complaintId,
      dto,
      utilisateur,
    );
  }

  @Get()
  @Roles(UserRole.CLIENT, UserRole.ADMIN, UserRole.AGRICULTEUR)
  @ApiOperation({ summary: "Consulter l'historique des échanges" })
  @ApiParam({
    name: 'complaintId',
    description: 'Identifiant MongoDB (ObjectId) de la réclamation',
    example: '6758c1a2e4b0f12a34567891',
  })
  @ApiOkResponse({
    description: 'Messages de la réclamation, du plus ancien au plus récent',
    type: [ComplaintMessageResponseDto],
  })
  @ApiBadRequestResponse({
    description: 'Identifiant de réclamation invalide',
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Accès non autorisé à cette réclamation',
    type: ErrorResponseDto,
  })
  @ApiNotFoundResponse({
    description: 'Réclamation introuvable',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  obtenirMessagesParReclamation(
    @Param('complaintId', ParseObjectIdPipe) complaintId: string,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.complaintMessagesService.obtenirMessagesParReclamation(
      complaintId,
      utilisateur,
    );
  }
}
