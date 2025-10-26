# ms-pricing-api (reactive)
This is a reactive version of ms-pricing-api using Spring WebFlux + R2DBC (SQL Server).

How to run:
1. Build and run:
   - mvn -f ms-pricing-api clean package -DskipTests
   - java -jar ms-pricing-api/target/*.jar
Configuration: edit `ms-pricing-api/src/main/resources/application.yml` for DB connection.
