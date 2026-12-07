# Spring Boot Microservices: Product + Inventory + Gateway + Eureka

This project contains 4 Spring Boot services:

1. `eureka-server` - Service registry
2. `api-gateway` - Single API entry point
3. `product-service` - Product catalog API
4. `inventory-service` - Inventory/stock API

`product-service` calls `inventory-service` and returns stock state in product listing:

- `IN_STOCK` when quantity > 0
- `OUT_OF_STOCK` when quantity = 0 or SKU not found in inventory

## Architecture

Client -> API Gateway -> Product Service -> Inventory Service  
Eureka provides service discovery for Gateway and services.

## Prerequisites

- Java 17
- Maven 3.9+
- MySQL (AWS RDS MySQL supported)

## SQL setup

When `product-service` and `inventory-service` start, they automatically create/update table structures in RDS (`spring.jpa.hibernate.ddl-auto=update`).

Run these scripts against MySQL only to insert sample data:

- [product_service_schema_and_data.sql](C:/microservice-project/sql/product_service_schema_and_data.sql)
- [inventory_service_schema_and_data.sql](C:/microservice-project/sql/inventory_service_schema_and_data.sql)

## Run locally

Start services in this order:

1. `eureka-server`
2. `inventory-service`
3. `product-service`
4. `api-gateway`

### Build all modules

```bash
mvn clean package
```

### Run each service

```bash
cd eureka-server && mvn spring-boot:run
cd inventory-service && mvn spring-boot:run
cd product-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

## API URLs

Direct:

- `GET http://localhost:8081/api/products`
- `GET http://localhost:8081/api/products/{id}`
- `POST http://localhost:8081/api/products`
- `PUT http://localhost:8081/api/products/{id}`
- `DELETE http://localhost:8081/api/products/{id}`
- `GET http://localhost:8082/api/inventory?sku=SKU-IPHONE-15&sku=SKU-S24-ULTRA`
- `GET http://localhost:8082/api/inventory/items`
- `GET http://localhost:8082/api/inventory/{id}`
- `POST http://localhost:8082/api/inventory`
- `PUT http://localhost:8082/api/inventory/{id}`
- `DELETE http://localhost:8082/api/inventory/{id}`

Via gateway:

- `GET http://localhost:8080/api/products`
- `GET http://localhost:8080/api/products/{id}`
- `POST http://localhost:8080/api/products`
- `PUT http://localhost:8080/api/products/{id}`
- `DELETE http://localhost:8080/api/products/{id}`
- `GET http://localhost:8080/api/inventory?sku=SKU-IPHONE-15&sku=SKU-S24-ULTRA`
- `GET http://localhost:8080/api/inventory/items`
- `GET http://localhost:8080/api/inventory/{id}`
- `POST http://localhost:8080/api/inventory`
- `PUT http://localhost:8080/api/inventory/{id}`
- `DELETE http://localhost:8080/api/inventory/{id}`

## EC2 manual deployment (4 EC2 instances + 1 RDS)

Assumption:

- EC2-1: API Gateway
- EC2-2: Eureka
- EC2-3: Product Service
- EC2-4: Inventory Service
- RDS: MySQL

### 1) Security groups

- Eureka (8761) open to internal service SGs
- Gateway (8080) open to client/public as needed
- Product (8081) open to gateway + internal services
- Inventory (8082) open to gateway + product
- RDS (3306) allow inbound from Product + Inventory SGs only

### 2) Install Java 17 and Maven on each EC2

On Amazon Linux:

```bash
sudo dnf update -y
sudo dnf install -y java-17-amazon-corretto maven
java -version
mvn -version
```

### 3) Copy code to EC2 and build

On each EC2:

```bash
mvn clean package -DskipTests
```

JAR locations:

- [eureka-server/target/](C:/microservice-project/eureka-server/target)
- [api-gateway/target/](C:/microservice-project/api-gateway/target)
- [product-service/target/](C:/microservice-project/product-service/target)
- [inventory-service/target/](C:/microservice-project/inventory-service/target)

### 4) Configure RDS

Table structure is auto-managed by services.  
Run SQL files from [sql/](C:/microservice-project/sql) only for sample records.

### 5) Start Eureka (EC2-2)

```bash
export EUREKA_HOST=<EC2-2-PUBLIC-DNS-OR-IP>
java -jar eureka-server-1.0.0.jar
```

### 6) Start Inventory (EC2-4)

```bash
export EUREKA_SERVER_URL=http://<EC2-2-PUBLIC-DNS-OR-IP>:8761/eureka/
export RDS_HOST=<RDS-ENDPOINT>
export RDS_PORT=3306
export INVENTORY_DB=inventory_db
export RDS_USERNAME=<RDS-USERNAME>
export RDS_PASSWORD=<RDS-PASSWORD>
java -jar inventory-service-1.0.0.jar
```

### 7) Start Product (EC2-3)

```bash
export EUREKA_SERVER_URL=http://<EC2-2-PUBLIC-DNS-OR-IP>:8761/eureka/
export RDS_HOST=<RDS-ENDPOINT>
export RDS_PORT=3306
export PRODUCT_DB=product_db
export RDS_USERNAME=<RDS-USERNAME>
export RDS_PASSWORD=<RDS-PASSWORD>
java -jar product-service-1.0.0.jar
```

### 8) Start API Gateway (EC2-1)

```bash
export EUREKA_SERVER_URL=http://<EC2-2-PUBLIC-DNS-OR-IP>:8761/eureka/
java -jar api-gateway-1.0.0.jar
```

### 9) Verify deployment

From anywhere that can access gateway:

```bash
curl http://<EC2-1-PUBLIC-DNS-OR-IP>:8080/api/products
```

Expected: product list with `availableQuantity` and `stockStatus` (`IN_STOCK` / `OUT_OF_STOCK`).

## Important config files to edit

- [eureka-server/src/main/resources/application.properties](C:/microservice-project/eureka-server/src/main/resources/application.properties)
- [api-gateway/src/main/resources/application.properties](C:/microservice-project/api-gateway/src/main/resources/application.properties)
- [product-service/src/main/resources/application.properties](C:/microservice-project/product-service/src/main/resources/application.properties)
- [inventory-service/src/main/resources/application.properties](C:/microservice-project/inventory-service/src/main/resources/application.properties)

Inside these files, markers are already added:

- `CHANGE FOR EC2`
- `CHANGE FOR RDS`
