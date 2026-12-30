import {
  Body,
  Controller,
  Get,
  Headers,
  HttpCode,
  HttpStatus,
  Param,
  Patch,
  Post,
  Query,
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
  ApiQuery,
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
import { ComplaintsService } from './complaints.service';
import {
  ComplaintResponseDto,
  ComplaintWithClientResponseDto,
} from './dto/complaint-response.dto';
import { CreateComplaintDto } from './dto/create-complaint.dto';
import { UpdateComplaintStatusDto } from './dto/update-complaint-status.dto';
import { ComplaintStatus } from './enums/complaint-status.enum';

@ApiTags('complaints')
@ApiBearerAuth('bearer')
@UseGuards(UtilisateurGuard, RolesGuard)
@Controller('complaints')
export class ComplaintsController {
  constructor(private readonly complaintsService: ComplaintsService) {}

  @Post()
  @HttpCode(HttpStatus.CREATED)
  @Roles(UserRole.CLIENT)
  @ApiOperation({
    summary: 'Créer une réclamation associée à une commande',
    description:
      'Requiert le rôle CLIENT. Vérifie la commande auprès de MS3 avant création.',
  })
  @ApiCreatedResponse({
    description: 'Réclamation créée avec le statut OPEN',
    type: ComplaintResponseDto,
  })
  @ApiBadRequestResponse({
    description: 'Données invalides ou identifiant de commande invalide',
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle CLIENT requis ou accès refusé par MS3',
    type: ErrorResponseDto,
  })
  @ApiNotFoundResponse({
    description: 'Commande introuvable dans MS3',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 ou MS3 indisponible',
    type: ErrorResponseDto,
  })
  creerReclamation(
    @Body() dto: CreateComplaintDto,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.complaintsService.creerReclamation(dto, utilisateur);
  }

  @Get('mine')
  @Roles(UserRole.CLIENT)
  @ApiOperation({ summary: 'Consulter ses réclamations' })
  @ApiOkResponse({
    description: 'Réclamations du client connecté',
    type: [ComplaintResponseDto],
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle CLIENT requis',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  obtenirMesReclamations(@CurrentUser() utilisateur: UtilisateurReferenceDto) {
    return this.complaintsService.obtenirMesReclamations(utilisateur);
  }

  @Get()
  @Roles(UserRole.ADMIN, UserRole.AGRICULTEUR)
  @ApiOperation({
    summary: 'Consulter les réclamations',
    description:
      'ADMIN consulte toutes les réclamations ; AGRICULTEUR consulte uniquement les réclamations qui le concernent.',
  })
  @ApiOkResponse({
    description: 'Liste des réclamations',
    type: [ComplaintResponseDto],
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle ADMIN ou AGRICULTEUR requis',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  obtenirToutesLesReclamations(
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.complaintsService.obtenirToutesLesReclamations(utilisateur);
  }

  @Get(':id')
  @Roles(UserRole.CLIENT, UserRole.ADMIN, UserRole.AGRICULTEUR)
  @ApiOperation({ summary: "Consulter le détail d'une réclamation" })
  @ApiParam({
    name: 'id',
    description: 'Identifiant MongoDB (ObjectId) de la réclamation',
    example: '6758c1a2e4b0f12a34567891',
  })
  @ApiQuery({
    name: 'includeUsers',
    required: false,
    type: Boolean,
    description:
      'Si true, enrichit la réclamation avec les informations du client depuis MS1 via Eureka',
  })
  @ApiOkResponse({
    description: 'Détail de la réclamation (éventuellement enrichi avec le profil client MS1)',
    type: ComplaintWithClientResponseDto,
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
  obtenirReclamationParId(
    @Param('id', ParseObjectIdPipe) id: string,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
    @Query('includeUsers') includeUsers?: string,
    @Headers('authorization') authorization?: string,
  ) {
    if (includeUsers === 'true') {
      return this.complaintsService.obtenirReclamationAvecClient(
        id,
        utilisateur,
        authorization,
      );
    }
    return this.complaintsService.obtenirReclamationParId(id, utilisateur);
  }

  @Patch(':id/status')
  @Roles(UserRole.ADMIN, UserRole.AGRICULTEUR)
  @ApiOperation({
    summary: 'Modifier le statut ou clôturer une réclamation',
    description:
      "Ouvert à ADMIN et à l'AGRICULTEUR concerné (y compris pour clôturer avec le statut CLOSED).",
  })
  @ApiParam({
    name: 'id',
    description: 'Identifiant MongoDB (ObjectId) de la réclamation',
    example: '6758c1a2e4b0f12a34567891',
  })
  @ApiOkResponse({
    description: 'Statut mis à jour',
    type: ComplaintResponseDto,
  })
  @ApiBadRequestResponse({
    description: 'Identifiant invalide, transition de statut invalide ou réclamation déjà clôturée',
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: "Rôle ADMIN ou AGRICULTEUR concerné requis",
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
  modifierStatut(
    @Param('id', ParseObjectIdPipe) id: string,
    @Body() dto: UpdateComplaintStatusDto,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    if (dto.statut === ComplaintStatus.CLOSED) {
      return this.complaintsService.cloturerReclamation(id, utilisateur);
    }

    return this.complaintsService.modifierStatut(id, dto, utilisateur);
  }
}
