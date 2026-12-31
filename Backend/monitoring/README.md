# Monitoring AgriLink

Stack minimaliste de monitoring avec **Prometheus**, **Grafana** et les exporters de bases de données (**MySQL** MS3/MS4/MS5, **MongoDB** MS7).

## Structure du dossier

- `prometheus.yml` : configuration des targets scrapées toutes les 15s
- `grafana/provisioning/datasources/prometheus.yml` : datasource Prometheus (`uid: prometheus`)
- `grafana/provisioning/dashboards/dashboards.yml` : provisioning automatique du dashboard
- `grafana/provisioning/dashboards/01-system-overview.json` : dashboard unique **AgriLink - System Overview** (filtre par microservice, UP/DOWN, CPU, RAM, requêtes HTTP, disponibilité BDD)
- `grafana/provisioning/alerting/agrilink-alerts.yml` : alerte critique **Microservice DOWN**

## Accès

- **Prometheus** : `http://localhost:9090/targets`
- **Grafana** : `http://localhost:3000` (`admin` / `admin`) → **Dashboards → AgriLink → AgriLink - System Overview**

## Démarrage

```powershell
docker compose up -d --remove-orphans prometheus mongodb-exporter ms3-mysql-exporter ms4-mysql-exporter ms5-mysql-exporter grafana
```
