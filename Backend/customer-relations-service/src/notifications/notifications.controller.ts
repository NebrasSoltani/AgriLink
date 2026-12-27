import {
  Controller,
  Get,
  Param,
  Patch,
  UseGuards,
} from '@nestjs/common';
import {
  ApiBearerAuth,
  ApiOkResponse,
  ApiOperation,
  ApiTags,
} from '@nestjs/swagger';
import { CurrentUser } from '../common/decorators/current-user.decorator';
import { Roles } from '../common/decorators/roles.decorator';
import { UtilisateurReferenceDto } from '../common/dto/references/utilisateur-reference.dto';
import { UserRole } from '../common/enums/user-role.enum';
import { RolesGuard } from '../common/guards/roles.guard';
import { UtilisateurGuard } from '../common/guards/utilisateur.guard';
import { ParseObjectIdPipe } from '../common/pipes/parse-object-id.pipe';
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
    summary: "Consulter les notifications d'avis reçues par l'agriculteur connecté",
  })
  @ApiOkResponse({ description: 'Liste des notifications RabbitMQ persistées' })
  obtenirMesNotifications(
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.notificationsService.getFarmerNotifications(utilisateur);
  }

  @Patch('read-all')
  @Roles(UserRole.AGRICULTEUR)
  @ApiOperation({ summary: 'Marquer toutes mes notifications comme lues' })
  marquerToutCommeLu(@CurrentUser() utilisateur: UtilisateurReferenceDto) {
    return this.notificationsService.markAllAsRead(utilisateur);
  }

  @Patch(':id/read')
  @Roles(UserRole.AGRICULTEUR)
  @ApiOperation({ summary: 'Marquer une notification comme lue' })
  marquerCommeLue(
    @Param('id', ParseObjectIdPipe) id: string,
    @CurrentUser() utilisateur: UtilisateurReferenceDto,
  ) {
    return this.notificationsService.markAsRead(id, utilisateur);
  }
}
