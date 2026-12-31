# Script pour compiler tous les services Java et créer les images Docker

Write-Host "Compilation des services Java..." -ForegroundColor Green

# MS2 - Agricultural Management
Write-Host "`nCompiling MS2 (Agricultural Management)..." -ForegroundColor Yellow
cd Backend/agricultural-management-service
./mvnw clean package -DskipTests

# MS3 - Order Service  
Write-Host "`nCompiling MS3 (Order Service)..." -ForegroundColor Yellow
cd ../order-service
./mvnw clean package -DskipTests

# MS4 - Delivery Service
Write-Host "`nCompiling MS4 (Delivery Service)..." -ForegroundColor Yellow
cd ../delivery-service
./mvnw clean package -DskipTests

# MS5 - Cooperative Management
Write-Host "`nCompiling MS5 (Cooperative Management)..." -ForegroundColor Yellow
cd ../cooperative-management-service
./mvnw clean package -DskipTests

# MS6 - Quality Certification (Java 21 required)
Write-Host "`nCompiling MS6 (Quality Certification)..." -ForegroundColor Yellow
cd ../quality-certification-service
./mvnw clean package -DskipTests

# Retour au dossier Backend
cd ..

Write-Host "`nCréation des images Docker..." -ForegroundColor Green
docker-compose build

Write-Host "`n✅ Toutes les images ont été créées avec succès!" -ForegroundColor Green
