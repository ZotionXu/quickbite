# Deploying QuickBite to AWS

Target: one Docker image (Spring Boot API + React app) on **AWS App Runner**,
image stored in **Amazon ECR**, data in **Amazon RDS for PostgreSQL**.

```
browser ──HTTPS──> App Runner (quickbite container :8080) ──VPC connector──> RDS PostgreSQL (private)
```

> These services cost money while they run. Check the App Runner and RDS pricing pages,
> set an AWS Budgets alert before you start, and delete everything (last section) when you're done.

Commands use `us-west-2`; change `REGION` if you prefer another region.

## 0. Try it locally first

```
docker compose up --build      # Postgres + app, then open http://localhost:8080
```

## 1. Database: RDS for PostgreSQL

In the RDS console, **Create database**:
- Engine PostgreSQL 16, template **Free tier** if your account is eligible (otherwise Dev/Test, smallest instance)
- DB instance identifier `quickbite-db`, master username `quickbite`, choose a strong password
- **Public access: No** (only the app can reach it)
- Additional configuration → Initial database name `quickbite`

Note the **endpoint** and the security group (call it `rds-sg`). Flyway creates the tables
and seed data the first time the app starts.

## 2. Image: build and push to ECR

```
REGION=us-west-2
ACCOUNT=$(aws sts get-caller-identity --query Account --output text)
REPO=$ACCOUNT.dkr.ecr.$REGION.amazonaws.com/quickbite

aws ecr create-repository --repository-name quickbite --region $REGION
aws ecr get-login-password --region $REGION | docker login --username AWS --password-stdin $ACCOUNT.dkr.ecr.$REGION.amazonaws.com

# Apple Silicon Macs build arm64 by default; App Runner runs x86_64, so ask for amd64.
docker build --platform linux/amd64 -t $REPO:latest .
docker push $REPO:latest
```

## 3. App: App Runner

In the App Runner console, **Create service**:
- Source: **Container registry → Amazon ECR**, image `quickbite:latest`, let it create the ECR access role
- Port **8080**, 1 vCPU / 2 GB
- Environment variables:
  - `DATABASE_HOST` = the RDS endpoint
  - `DATABASE_USERNAME` = `quickbite`
  - `DATABASE_PASSWORD` = the RDS password (better: store it in Secrets Manager and reference it)
  - `COOKIE_SECURE` = `true` (App Runner serves HTTPS)
- Health check: **HTTP**, path `/actuator/health`
- Auto scaling: max **1** instance for now (logins are kept in the instance's memory; see below)
- Networking → Outgoing traffic: **Custom VPC**, add a VPC connector in the same VPC as RDS,
  with its own security group (call it `apprunner-sg`)

Then allow the app to reach the database: edit `rds-sg` → inbound rule **PostgreSQL 5432**,
source `apprunner-sg`.

When the service is Running, open its default domain (`https://xxxx.us-west-2.awsapprunner.com`).

## 4. Update after a code change

```
docker build --platform linux/amd64 -t $REPO:latest . && docker push $REPO:latest
aws apprunner start-deployment --service-arn <service ARN> --region $REGION
```

## Known limits / next steps

- Sessions live in the app's memory, so a restart logs everyone out and more than one instance
  would need sticky sessions or shared sessions (Spring Session JDBC).
- CSRF protection is off; turn it on (CSRF token or a stricter cookie setup) before real users.

## Delete everything

App Runner: delete the service and the VPC connector. RDS: delete `quickbite-db`
(skip the final snapshot if you don't need the data). ECR: `aws ecr delete-repository --repository-name quickbite --force`.
