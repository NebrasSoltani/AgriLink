import { ValidationPipe } from '@nestjs/common';
import { NestFactory } from '@nestjs/core';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { AppModule } from './app.module';
import { EurekaService } from './eureka/eureka.service';
import { AllExceptionsFilter } from './common/filters/all-exceptions.filter';
import { loadConfigFromServer } from './config/config-server.loader';

async function bootstrap() {
  await loadConfigFromServer();
  const app = await NestFactory.create(AppModule);

  app.setGlobalPrefix('api/ms7');
  app.useGlobalPipes(
    new ValidationPipe({
      whitelist: true,
      forbidNonWhitelisted: true,
      transform: true,
      transformOptions: { enableImplicitConversion: true },
    }),
  );
  app.useGlobalFilters(new AllExceptionsFilter());
  app.enableShutdownHooks();

  const port = process.env.PORT ?? 3007;
  const gatewayUrl = process.env.GATEWAY_PUBLIC_URL ?? 'http://localhost:9000';

  const config = new DocumentBuilder()
    .setTitle('AgriLink MS7 - Customer Relations')
    .setDescription(
      'Gestion des avis, des réclamations, des messages et des notifications d’avis. ' +
        'Documentation accessible via l’API Gateway (`/api/ms7/docs`). ' +
        'Identité vérifiée par MS1 avec le jeton Bearer Keycloak. Commandes vérifiées par MS3.',
    )
    .setVersion('1.0')
    .addServer(gatewayUrl, 'API Gateway (recommandé)')
    .addServer(`http://localhost:${port}`, 'Accès direct MS7 (dev)')
    .addBearerAuth(
      {
        type: 'http',
        scheme: 'bearer',
        bearerFormat: 'JWT',
        name: 'Authorization',
        in: 'header',
        description:
          'Jeton JWT Keycloak. Coller uniquement le token (le préfixe "Bearer " est ajouté automatiquement).',
      },
      'bearer',
    )
    .addTag('reviews', 'Avis et notes sur les agriculteurs')
    .addTag('complaints', 'Réclamations clients liées aux commandes')
    .addTag('complaint-messages', 'Messages échangés sur une réclamation')
    .addTag('notifications', "Notifications d'avis reçues par les agriculteurs")
    .addTag('users (MS1)', 'Relais profil et résumé utilisateur depuis MS1')
    .addTag('health', 'Vérification de disponibilité du service')
    .build();

  const document = SwaggerModule.createDocument(app, config);
  SwaggerModule.setup('docs', app, document, {
    useGlobalPrefix: true,
    customSiteTitle: 'AgriLink MS7 - Swagger UI',
    swaggerOptions: {
      persistAuthorization: true,
    },
  });

  await app.listen(port);
   // Enregistrer NestJS dans Eureka
    app.get(EurekaService).register();
}

void bootstrap();
