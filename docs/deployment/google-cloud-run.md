# Google Cloud Run Deployment

## Overview

After my AWS Free Tier period was ending, I decided to move the backend deployment to Google Cloud Run.
I wanted to continue gaining experience with cloud deployment while keeping the project's hosting costs within the free usage limits offered by Google Cloud.

Cloud Run provides a managed environment for deploying containerized applications, allowing the backend to run without requiring me to manage a virtual machine directly.

The current deployment uses Google Cloud Run to host the Spring Boot backend, Neon to host the PostgreSQL database, and Vercel to host the Next.js frontend.

## Deployment Architecture

The application is deployed across three services:

- **Vercel:** Hosts the Next.js frontend.
- **Google Cloud Run:** Hosts the containerized Spring Boot backend and exposes the REST API.
- **Neon:** Hosts the PostgreSQL database used by the backend.

### Request Flow

1. A user accesses the frontend hosted on Vercel.
2. The frontend sends HTTP requests to the backend REST API hosted on Google Cloud Run.
3. The backend processes the requests and communicates with the Neon PostgreSQL database when data needs to be retrieved or updated.
4. The backend returns the API response to the frontend, which displays the results to the user.

## Containerization

The Spring Boot backend is packaged as a Docker image using a multi-stage Dockerfile.

The first stage uses eclipse-temurin:21-jdk-jammy and runs the Gradle build to generate the executable Spring Boot JAR.
Unit and integration tests are skipped during this step because they are handled separately by the project's CI workflow.

The second stage uses the base image and copies the generated JAR from the build stage into the runtime image.
The container exposes port 8080 and starts the application using java -jar app.jar.

Using a multi-stage build separates the build process from the runtime image, so Gradle and the project source files are not needed in the final application image.

## Deploying to Cloud Run

The deployment process uses Docker to build the backend image locally and Google Artifact Registry to store it before deploying it to Cloud Run.

The general deployment workflow is:

1. **Build the Docker image:** Build the Spring Boot backend image locally using the project's Dockerfile.
2. **Push to Artifact Registry:** Upload the built image to the Google Artifact Registry repository.
3. **Deploy to Cloud Run:** Deploy the image from Artifact Registry as a Cloud Run service.
4. **Update the deployment:** When changes are made to the backend, build and push an updated image, then deploy the new image to Cloud Run.

The deployed backend runs as the ums-backend Cloud Run service in the us-east4 region.

## Environment Configuration

The backend's environment variables are configured through the Google Cloud Run service settings rather than being hardcoded into the Docker image.

These variables provide the application with the configuration needed to run in the cloud environment, including:

- **Database connection:** Connection details and credentials for the Neon PostgreSQL database.
- **Admin password:** Password for the initial admin account created for the first time the application is launched.
- **Frontend origin:** Origin URL for CORS configuration.

Keeping these values outside the Docker image allows the same image to be deployed with different configuration values without rebuilding it.
It also avoids including database credentials and other sensitive configuration directly in the image.

## Service Configuration

The backend is deployed as a Cloud Run service with the following configuration:

- **Service name:** `ums-backend`
- **Region:** `us-east4`
- **Ingress:** Set to `All`, allowing requests from external networks.
- **Authentication:** Public access is enabled, allowing unauthenticated requests to reach the application.
- **HTTPS endpoint:** The default Cloud Run HTTPS endpoint is enabled.
- **Container port:** `8080`, matching the port exposed by the Docker image.

Although the Cloud Run service allows public access, application-level authentication and authorization are still enforced by Spring Security.
Protected API endpoints require valid JWT access tokens, and role-based access controls determine which operations users can perform.

## Lessons Learned

### Managed Services vs. Virtual Machines

Moving from AWS EC2 to Google Cloud Run reduced the amount of infrastructure I needed to manage.
With EC2, I was responsible for configuring the virtual machine, managing its file system, installing software, and setting up services such as Nginx and systemd.

With Cloud Run, I could focus more on packaging and deploying the application as a Docker container rather than managing the underlying server environment.

### Containerization and Portability

I initially used Docker and Docker Compose to simplify running the application locally and gain experience with containerization.
Moving to Cloud Run gave me an opportunity to extend that experience to cloud deployment.

I learned how to package the Spring Boot application into a Docker image using a multi-stage build, store the image in Artifact Registry, and deploy it to Cloud Run.

### Learning a New Cloud Platform

Google Cloud was a new platform for me, so I relied on documentation and step-by-step instructions to learn how to use Artifact Registry and Cloud Run.
This gave me hands-on experience with Google's container deployment services and helped me become more familiar with navigating a cloud environment I hadn't used before.

### Cloud Hosting Costs and Resource Usage

This experience taught me to consider application usage and resource requirements when choosing a cloud hosting platform.
Since this project has relatively low usage, Google Cloud Run's free usage allowances made it a cost-effective option for continuing to host the backend without maintaining a virtual machine.