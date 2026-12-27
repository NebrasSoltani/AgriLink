import { Module } from '@nestjs/common';
import { MongooseModule } from '@nestjs/mongoose';
import { UserManagementModule } from '../user-management/user-management.module';
import { NotificationsController } from './notifications.controller';
import { NotificationsService } from './notifications.service';
import {
  FarmerNotification,
  FarmerNotificationSchema,
} from './schemas/notification.schema';

@Module({
  imports: [
    UserManagementModule,
    MongooseModule.forFeature([
      { name: FarmerNotification.name, schema: FarmerNotificationSchema },
    ]),
  ],
  controllers: [NotificationsController],
  providers: [NotificationsService],
  exports: [NotificationsService],
})
export class NotificationsModule {}
