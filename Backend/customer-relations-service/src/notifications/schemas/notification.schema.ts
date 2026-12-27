import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { HydratedDocument } from 'mongoose';

export type FarmerNotificationDocument = HydratedDocument<FarmerNotification>;

@Schema({ collection: 'farmerNotifications', versionKey: false })
export class FarmerNotification {
  @Prop({ required: true, trim: true })
  agriculteurId: string;

  @Prop({ required: true, trim: true })
  reviewId: string;

  @Prop({ required: true, trim: true })
  commandeId: string;

  @Prop({ required: true, trim: true })
  clientId: string;

  @Prop({ required: true, min: 1, max: 5 })
  note: number;

  @Prop({ required: false, trim: true })
  commentaire?: string;

  @Prop({ required: true, trim: true })
  message: string;

  @Prop({ required: true, default: false })
  lu: boolean;

  @Prop({ required: true })
  dateCreation: Date;
}

export const FarmerNotificationSchema =
  SchemaFactory.createForClass(FarmerNotification);

FarmerNotificationSchema.index({ agriculteurId: 1, dateCreation: -1 });
