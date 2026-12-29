import {
  Injectable,
  Logger,
  NotFoundException,
  OnModuleDestroy,
  OnModuleInit,
} from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { InjectModel } from '@nestjs/mongoose';
import * as amqp from 'amqplib';
import { Model } from 'mongoose';
import { UtilisateurReferenceDto } from '../common/dto/references/utilisateur-reference.dto';
import {
  FarmerNotification,
  FarmerNotificationDocument,
} from './schemas/notification.schema';

export interface ReviewCreatedEvent {
  reviewId: string;
  agriculteurId: string;
  commandeId: string;
  clientId: string;
  note: number;
  commentaire?: string;
  dateCreation: string;
}

const EXCHANGE_NAME = 'agrilink.notifications';
const QUEUE_NAME = 'ms7.farmer.review.notifications';
const ROUTING_KEY = 'ms7.review.created';

@Injectable()
export class NotificationsService implements OnModuleInit, OnModuleDestroy {
  private readonly logger = new Logger(NotificationsService.name);
  private connection?: amqp.ChannelModel;
  private channel?: amqp.Channel;
  private readonly rabbitmqUrl: string;
  private readonly enabled: boolean;

  constructor(
    @InjectModel(FarmerNotification.name)
    private readonly notificationModel: Model<FarmerNotification>,
    private readonly configService: ConfigService,
  ) {
    this.enabled =
      (this.configService.get<string>('RABBITMQ_ENABLED') ?? 'true').toLowerCase() !==
      'false';
    this.rabbitmqUrl = (
      this.configService.get<string>('RABBITMQ_URL') ??
      'amqp://guest:guest@localhost:5672'
    ).trim();
  }

  async onModuleInit(): Promise<void> {
    if (!this.enabled) {
      this.logger.log('RabbitMQ désactivé (RABBITMQ_ENABLED=false)');
      return;
    }
    await this.connectAndConsume();
  }

  async onModuleDestroy(): Promise<void> {
    try {
      await this.channel?.close();
      await this.connection?.close();
    } catch {
      // Ignore shutdown cleanup errors
    }
  }

  async publishReviewCreated(event: ReviewCreatedEvent): Promise<void> {
    if (!this.enabled) {
      await this.persistNotification(event);
      return;
    }

    if (!this.channel) {
      await this.connectAndConsume();
    }

    if (this.channel) {
      try {
        const sent = this.channel.publish(
          EXCHANGE_NAME,
          ROUTING_KEY,
          Buffer.from(JSON.stringify(event)),
          { persistent: true, contentType: 'application/json' },
        );
        if (sent) {
          this.logger.log(
            `Événement RabbitMQ publié (${ROUTING_KEY}) pour agriculteur ${event.agriculteurId}`,
          );
          return;
        }
      } catch (error) {
        this.logger.warn(
          `Erreur publication RabbitMQ : ${error instanceof Error ? error.message : String(error)}`,
        );
      }
    }

    // Fallback local si RabbitMQ est momentanément indisponible
    await this.persistNotification(event);
  }

  async getFarmerNotifications(
    utilisateur: UtilisateurReferenceDto,
  ): Promise<FarmerNotificationDocument[]> {
    return this.notificationModel
      .find({ agriculteurId: utilisateur.id })
      .sort({ dateCreation: -1 })
      .limit(50)
      .exec();
  }

  async markAsRead(
    id: string,
    utilisateur: UtilisateurReferenceDto,
  ): Promise<FarmerNotificationDocument> {
    const updated = await this.notificationModel
      .findOneAndUpdate(
        { _id: id, agriculteurId: utilisateur.id },
        { lu: true },
        { returnDocument: 'after' },
      )
      .exec();

    if (!updated) {
      throw new NotFoundException('Notification introuvable');
    }
    return updated;
  }

  async markAllAsRead(
    utilisateur: UtilisateurReferenceDto,
  ): Promise<{ modifiedCount: number }> {
    const res = await this.notificationModel
      .updateMany(
        { agriculteurId: utilisateur.id, lu: false },
        { lu: true },
      )
      .exec();
    return { modifiedCount: res.modifiedCount ?? 0 };
  }

  private async connectAndConsume(): Promise<void> {
    try {
      this.connection = await amqp.connect(this.rabbitmqUrl);
      this.connection.on('error', err => {
        this.logger.warn(`Connexion RabbitMQ interrompue : ${err.message}`);
        this.channel = undefined;
      });
      this.connection.on('close', () => {
        this.channel = undefined;
      });

      this.channel = await this.connection.createChannel();
      await this.channel.assertExchange(EXCHANGE_NAME, 'topic', {
        durable: true,
      });
      await this.channel.assertQueue(QUEUE_NAME, { durable: true });
      await this.channel.bindQueue(QUEUE_NAME, EXCHANGE_NAME, ROUTING_KEY);

      await this.channel.consume(QUEUE_NAME, msg => {
        if (!msg) return;
        void this.handleMessage(msg);
      });

      this.logger.log(
        `Connecté à RabbitMQ (${EXCHANGE_NAME} -> ${QUEUE_NAME})`,
      );
    } catch (error) {
      this.channel = undefined;
      this.logger.warn(
        `RabbitMQ indisponible (${this.rabbitmqUrl}) : ${error instanceof Error ? error.message : String(error)}`,
      );
    }
  }

  private async handleMessage(msg: amqp.ConsumeMessage): Promise<void> {
    try {
      const event = JSON.parse(msg.content.toString()) as ReviewCreatedEvent;
      await this.persistNotification(event);
      this.channel?.ack(msg);
    } catch (error) {
      this.logger.error(
        `Échec traitement message RabbitMQ : ${error instanceof Error ? error.message : String(error)}`,
      );
      this.channel?.nack(msg, false, false);
    }
  }

  private async persistNotification(
    event: ReviewCreatedEvent,
  ): Promise<FarmerNotificationDocument> {
    const noteText = `${event.note}/5`;
    const message = event.commentaire
      ? `Nouvel avis (${noteText}) sur la commande n° ${event.commandeId} : « ${event.commentaire} »`
      : `Nouvel avis (${noteText}) reçu pour la commande n° ${event.commandeId}.`;

    const doc = new this.notificationModel({
      agriculteurId: event.agriculteurId,
      reviewId: event.reviewId,
      commandeId: event.commandeId,
      clientId: event.clientId,
      note: event.note,
      commentaire: event.commentaire,
      message,
      lu: false,
      dateCreation: event.dateCreation ? new Date(event.dateCreation) : new Date(),
    });
    return doc.save();
  }
}
