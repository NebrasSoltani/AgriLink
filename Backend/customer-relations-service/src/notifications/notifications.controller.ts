import { Controller, Get, Param, Patch, UseGuards } from '@nestjs/common';
import {
  ApiBadRequestResponse,
  ApiBearerAuth,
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
import {
  MarkAllNotificationsReadResponseDto,
  NotificationResponseDto,
} from './dto/notification-response.dto';
import { NotificationsService } from './notifications.service';

@ApiTags('notifications')
@ApiBearerAuth('bearer')
@UseGuards(UtilisateurGuard, RolesGuard)
@Controller('notifications')
export class NotificationsController {
  constructor(private readonly notificationsService: NotificationsService) {}

  @Get('mine')
  @Roles(UserRole.AGRICULTEUR)
  @ApiOperation({
    summary:
      "Consulter les notifications d'avis reçues par l'agriculteur connecté",
  })
  @ApiOkResponse({
    description: 'Liste des notifications RabbitMQ persistées (max 50)',
    type: [NotificationResponseDto],
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle AGRICULTEUR requis',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  obtenirMesNotifications(
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.notificationsService.getFarmerNotifications(utilisateur);
  }

  @Patch('read-all')
  @Roles(UserRole.AGRICULTEUR)
  @ApiOperation({ summary: 'Marquer toutes mes notifications comme lues' })
  @ApiOkResponse({
    description: 'Nombre de notifications mises à jour',
    type: MarkAllNotificationsReadResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle AGRICULTEUR requis',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  marquerToutCommeLu(@CurrentUser() utilisateur: UtilisateurReferenceDto) {
    return this.notificationsService.markAllAsRead(utilisateur);
  }

  @Patch(':id/read')
  @Roles(UserRole.AGRICULTEUR)
  @ApiOperation({ summary: 'Marquer une notification comme lue' })
  @ApiParam({
    name: 'id',
    description: 'Identifiant MongoDB (ObjectId) de la notification',
    example: '6758c1a2e4b0f12a34567893',
  })
  @ApiOkResponse({
    description: 'Notification marquée comme lue',
    type: NotificationResponseDto,
  })
  @ApiBadRequestResponse({
    description: 'Identifiant de notification invalide',
    type: ErrorResponseDto,
  })
  @ApiUnauthorizedResponse({
    description: 'Jeton Bearer absent ou invalide',
    type: ErrorResponseDto,
  })
  @ApiForbiddenResponse({
    description: 'Rôle AGRICULTEUR requis',
    type: ErrorResponseDto,
  })
  @ApiNotFoundResponse({
    description: 'Notification introuvable',
    type: ErrorResponseDto,
  })
  @ApiServiceUnavailableResponse({
    description: 'MS1 indisponible',
    type: ErrorResponseDto,
  })
  marquerCommeLue(
    @Param('id', ParseObjectIdPipe) id: string,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.notificationsService.markAsRead(id, utilisateur);
  }
}
