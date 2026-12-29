import { Logger } from '@nestjs/common';

interface PropertySource {
  name?: string;
  source?: Record<string, unknown>;
}

interface ConfigServerResponse {
  propertySources?: PropertySource[];
}

const logger = new Logger('ConfigServerLoader');

/**
 * Charge la configuration depuis Spring Cloud Config Server au démarrage
 * avant l'initialisation du contexte NestJS.
 *
 * Les variables déjà définies dans `process.env` (ex: variables Docker)
 * conservent la priorité.
 */
export async function loadConfigFromServer(): Promise<void> {
  if ((process.env.CONFIG_SERVER_ENABLED ?? 'true').toLowerCase() === 'false') {
    logger.log('Config Server désactivé (CONFIG_SERVER_ENABLED=false).');
    return;
  }

  const baseUrl = (
    process.env.CONFIG_SERVER_URL ?? 'http://localhost:8888'
  ).replace(/\/+$/, '');
  const appName = process.env.CONFIG_APP_NAME ?? 'customer-relations-service';
  const profile = process.env.CONFIG_PROFILE ?? 'default';
  const timeoutMs = Number(process.env.CONFIG_SERVER_TIMEOUT_MS ?? 5000);
  const url = `${baseUrl}/${encodeURIComponent(appName)}/${encodeURIComponent(profile)}`;

  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);

  try {
    const response = await fetch(url, { signal: controller.signal });
    if (!response.ok) {
      logger.warn(
        `Config Server a répondu ${response.status} sur ${url} — fallback sur l'environnement local/.env.`,
      );
      return;
    }

    const payload = (await response.json()) as ConfigServerResponse;
    const sources = Array.isArray(payload.propertySources)
      ? payload.propertySources
      : [];

    let loadedCount = 0;
    // Dans Spring Cloud Config, propertySources est ordonné de la plus prioritaire à la moins prioritaire.
    for (const propertySource of sources) {
      const entries = propertySource?.source;
      if (!entries || typeof entries !== 'object') {
        continue;
      }

      for (const [key, value] of Object.entries(entries)) {
        if (
          process.env[key] === undefined &&
          value !== null &&
          value !== undefined
        ) {
          process.env[key] = String(value);
          loadedCount += 1;
        }
      }
    }

    logger.log(
      `${loadedCount} propriété(s) chargée(s) depuis Config Server (${url}).`,
    );
  } catch (error) {
    const message = error instanceof Error ? error.message : String(error);
    logger.warn(
      `Impossible de joindre Config Server (${url}) : ${message} — fallback sur l'environnement local/.env.`,
    );
  } finally {
    clearTimeout(timer);
  }
}
