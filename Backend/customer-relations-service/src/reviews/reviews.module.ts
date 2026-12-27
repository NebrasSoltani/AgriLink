import { OrderManagementModule } from '../order-management/order-management.module';
import { Module } from '@nestjs/common';
import { MongooseModule } from '@nestjs/mongoose';
import { UserManagementModule } from '../user-management/user-management.module';
import { NotificationsModule } from '../notifications/notifications.module';
import { Review, ReviewSchema } from './schemas/review.schema';
import { ReviewsController } from './reviews.controller';
import { ReviewsService } from './reviews.service';

@Module({
  imports: [
    OrderManagementModule,
    MongooseModule.forFeature([{ name: Review.name, schema: ReviewSchema }]),
    UserManagementModule,
    NotificationsModule,
  ],
  controllers: [ReviewsController],
  providers: [ReviewsService],
  exports: [ReviewsService],
})
export class ReviewsModule {}
