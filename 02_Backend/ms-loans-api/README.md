# ms-loans-api (reactive)
This is a reactive version of ms-loans-api using Spring WebFlux + R2DBC (SQL Server).

How to run:
1. Build and run:
   - mvn -f ms-loans-api clean package -DskipTests
   - java -jar ms-loans-api/target/*.jar
Configuration: edit `ms-loans-api/src/main/resources/application.yml` for DB connection.