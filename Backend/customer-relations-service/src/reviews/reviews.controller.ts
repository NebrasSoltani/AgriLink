import {
  Body,
  Controller,
  Delete,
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
  ApiConflictResponse,
  ApiCreatedResponse,
  ApiForbiddenResponse,
  ApiNoContentResponse,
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
import { ParseExternalIdPipe } from '../common/pipes/parse-external-id.pipe';
import { ParseObjectIdPipe } from '../common/pipes/parse-object-id.pipe';
import { CreateReviewDto } from './dto/create-review.dto';
import {
  FarmerRatingAverageDto,
  ReviewResponseDto,
  ReviewWithUsersResponseDto,
} from './dto/review-response.dto';
import { UpdateReviewDto } from './dto/update-review.dto';
import { ReviewsService } from './reviews.service';

@ApiTags('reviews')
@Controller('reviews')
export class ReviewsController {
  constructor(private readonly reviewsService: ReviewsService) {}

  @Post()
  @HttpCode(HttpStatus.CREATED)
  @UseGuards(UtilisateurGuard, RolesGuard)
  @Roles(UserRole.CLIENT)
  @ApiBearerAuth('bearer')
  @ApiOperation({
    summary: 'Noter un agriculteur après une commande',
    description:
      'Requiert le rôle CLIENT. Vérifie que la commande existe dans MS3, appartient au client et est livrée.',
  })
  @ApiCreatedResponse({ description: 'Avis créé', type: ReviewResponseDto })
  @ApiBadRequestResponse({
    description: 'Corps de requête invalide ou commande non éligible',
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
  @ApiConflictResponse({
    description: 'Un avis existe déjà pour cette commande',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 ou MS3 indisponible',
    type: ErrorResponseDto,
  })
  creerAvis(
    @Body() dto: CreateReviewDto,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.reviewsService.creerAvis(dto, utilisateur);
  }

  @Get('agriculteur/:id/average')
  @ApiOperation({
    summary: "Consulter la moyenne des avis d'un agriculteur",
    description: 'Endpoint public (accessible sans jeton Bearer via la Gateway).',
  })
  @ApiParam({
    name: 'id',
    description: "Identifiant externe (Keycloak UUID) de l'agriculteur",
    example: 'agri-001',
  })
  @ApiOkResponse({
    description: "Moyenne et nombre total d'avis de l'agriculteur",
    type: FarmerRatingAverageDto,
  })
  @ApiBadRequestResponse({
    description: "Identifiant d'agriculteur invalide",
    type: ErrorResponseDto,
  })
  calculerMoyenneNotes(@Param('id', ParseExternalIdPipe) id: string) {
    return this.reviewsService.calculerMoyenneNotes(id);
  }

  @Get('agriculteur/:id')
  @ApiOperation({
    summary: "Consulter les avis d'un agriculteur",
    description: 'Endpoint public (accessible sans jeton Bearer via la Gateway).',
  })
  @ApiParam({
    name: 'id',
    description: "Identifiant externe (Keycloak UUID) de l'agriculteur",
    example: 'agri-001',
  })
  @ApiOkResponse({
    description: "Liste des avis de l'agriculteur",
    type: [ReviewResponseDto],
  })
  @ApiBadRequestResponse({
    description: "Identifiant d'agriculteur invalide",
    type: ErrorResponseDto,
  })
  obtenirAvisParAgriculteur(@Param('id', ParseExternalIdPipe) id: string) {
    return this.reviewsService.obtenirAvisParAgriculteur(id);
  }

  @Get(':id')
  @UseGuards(UtilisateurGuard, RolesGuard)
  @Roles(UserRole.CLIENT, UserRole.AGRICULTEUR)
  @ApiBearerAuth('bearer')
  @ApiOperation({
    summary: 'Consulter un avis (client auteur ou agriculteur concerné)',
  })
  @ApiParam({
    name: 'id',
    description: "Identifiant MongoDB (ObjectId) de l'avis",
    example: '6758c1a2e4b0f12a34567890',
  })
  @ApiQuery({
    name: 'includeUsers',
    required: false,
    type: Boolean,
    description:
      'Si true, enrichit la réponse avec les profils client et agriculteur depuis MS1 via Eureka',
  })
  @ApiOkResponse({
    description: "Détail de l'avis (éventuellement enrichi avec les profils MS1)",
    type: ReviewWithUsersResponseDto,
  })
  @ApiBadRequestResponse({
    description: "Identifiant d'avis invalide",
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: "Accès refusé : vous n'êtes ni l'auteur ni l'agriculteur concerné",
    type: ErrorResponseDto,
  })
  @ApiNotFoundResponse({
    description: 'Avis introuvable',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  obtenirAvisParId(
    @Param('id', ParseObjectIdPipe) id: string,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
    @Query('includeUsers') includeUsers?: string,
    @Headers('authorization') authorization?: string,
  ) {
    if (includeUsers === 'true') {
      return this.reviewsService.obtenirAvisAvecUtilisateurs(
        id,
        authorization,
        utilisateur,
      );
    }
    return this.reviewsService.obtenirAvisParIdAutorise(id, utilisateur);
  }

  @Patch(':id')
  @UseGuards(UtilisateurGuard, RolesGuard)
  @Roles(UserRole.CLIENT)
  @ApiBearerAuth('bearer')
  @ApiOperation({ summary: 'Modifier son propre avis' })
  @ApiParam({
    name: 'id',
    description: "Identifiant MongoDB (ObjectId) de l'avis",
    example: '6758c1a2e4b0f12a34567890',
  })
  @ApiOkResponse({ description: 'Avis modifié', type: ReviewResponseDto })
  @ApiBadRequestResponse({
    description: 'Identifiant ou données invalides',
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle CLIENT requis ou avis appartenant à un autre client',
    type: ErrorResponseDto,
  })
  @ApiNotFoundResponse({
    description: 'Avis introuvable',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  modifierAvis(
    @Param('id', ParseObjectIdPipe) id: string,
    @Body() dto: UpdateReviewDto,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.reviewsService.modifierAvis(id, dto, utilisateur);
  }

  @Delete(':id')
  @HttpCode(HttpStatus.NO_CONTENT)
  @UseGuards(UtilisateurGuard, RolesGuard)
  @Roles(UserRole.CLIENT)
  @ApiBearerAuth('bearer')
  @ApiOperation({ summary: 'Supprimer son propre avis' })
  @ApiParam({
    name: 'id',
    description: "Identifiant MongoDB (ObjectId) de l'avis",
    example: '6758c1a2e4b0f12a34567890',
  })
  @ApiNoContentResponse({ description: 'Avis supprimé' })
  @ApiBadRequestResponse({
    description: "Identifiant d'avis invalide",
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle CLIENT requis ou avis appartenant à un autre client',
    type: ErrorResponseDto,
  })
  @ApiNotFoundResponse({
    description: 'Avis introuvable',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  supprimerAvis(
    @Param('id', ParseObjectIdPipe) id: string,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.reviewsService.supprimerAvis(id, utilisateur);
  }
}
