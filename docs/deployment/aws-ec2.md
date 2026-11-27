# AWS EC2 Deployment

## Overview

The User Management System backend was initially deployed to Render, but I later migrated it to an Amazon EC2 instance to avoid the cold starts associated with Render's free-tier service.

The application ran on Amazon Linux 2023 using Java 21 and connected to a PostgreSQL database hosted by Neon. The deployment used Cloudflare Tunnel to provide a public HTTPS endpoint and Nginx as a reverse proxy to forward incoming requests to the Spring Boot application on port 8080. The frontend remained hosted separately on Vercel.

This deployment provided hands-on experience configuring a Linux-based EC2 instance, deploying and managing a Java application, configuring a reverse proxy, and integrating external services with an AWS-hosted application.

## Infrastructure

The backend was hosted on an Amazon EC2 virtual machine with the following configuration:

| Component | Configuration |
|---|---|
| Cloud Provider | Amazon Web Services (AWS) |
| Service | Amazon EC2 |
| Region | US East (N. Virginia) — `us-east-1` |
| Availability Zone | `us-east-1c` |
| Instance Type | `t3.micro` |
| Operating System | Amazon Linux 2023 |
| VPC | Default VPC |

### Security Group

The EC2 instance used a security group to control inbound network access.

| Type | Protocol | Port | Source | Purpose |
|---|---|---|---|---|
| SSH | TCP | 22 | Restricted to administrator's public IP (`/32`) | Remote server administration |

No inbound rules were configured for HTTP (80), HTTPS (443), or the Spring Boot application (8080). External application traffic was routed through Cloudflare Tunnel.

## Application Deployment

### Deployment Process

The backend was packaged as an executable Spring Boot JAR and transferred from the local development machine to the EC2 instance using `scp` (Secure Copy) over SSH.

The JAR was uploaded to `/opt/user-management-system/`, where it was launched using Java 21.

The application was configured as a `systemd` service, allowing it to run in the background, start automatically at boot, and restart if the application process exited.

### Environment Configuration

Application configuration was stored separately from the executable JAR in an external environment file located at `/opt/user-management-system/app.env`.

The Spring Boot systemd service loaded this file at startup, providing environment variables for database connection details and other application settings.

This kept sensitive configuration values outside the packaged application artifact.

### Service Management

The Spring Boot application, Nginx reverse proxy, and Cloudflare Tunnel were configured as Linux services managed by `systemd`.

This allowed each service to run in the background, start automatically when the EC2 instance booted, and be managed independently using `systemctl`.

| Service | Purpose |
|---|---|
| `springboot` | Runs the Spring Boot backend application |
| `nginx` | Handles incoming HTTP requests and forwards them to the backend |
| `cloudflared` | Maintains the Cloudflare Tunnel connection |

### Logging and Troubleshooting

Application logs were managed through `systemd` and could be accessed using `journalctl`.

The following command was used to view logs for the Spring Boot application:

```bash
sudo journalctl -u springboot
```

## Networking and Request Flow

### Nginx Reverse Proxy

Nginx was configured as a reverse proxy listening on port 80 for incoming HTTP requests.

Requests received by Nginx were forwarded to the Spring Boot application running locally on port 8080 (`127.0.0.1:8080`).

This allowed the backend application to remain on its internal application port while Nginx handled incoming requests from the Cloudflare Tunnel.

### Cloudflare Tunnel

Cloudflare Quick Tunnel provided a temporary public HTTPS endpoint for accessing the backend without requiring inbound HTTP, HTTPS, or application-port rules in the EC2 security group.

The `cloudflared` service was configured to forward incoming tunnel traffic to Nginx at `http://127.0.0.1:80`.

The tunnel maintained an outbound connection from the EC2 instance to Cloudflare, allowing external requests to reach the application without directly exposing the Spring Boot port.

Because this was a Quick Tunnel, its public URL was temporary and could change whenever the tunnel restarted. When this happened, the frontend's backend API URL configuration on Vercel had to be updated.

The Cloudflare Tunnel process was managed by systemd and configured to start automatically when the instance booted.

```text
Vercel Frontend
      |
      v
Cloudflare Tunnel (HTTPS)
      |
      v
Nginx (Port 80)
      |
      v
Spring Boot (Port 8080)
      |
      v
Neon PostgreSQL
```

## Configuration and Security

### Database Configuration

The application connected to a PostgreSQL database hosted by Neon. Database connection settings were stored in the external `app.env` file rather than hardcoded in the application.

The following environment variables were supplied to the Spring Boot service:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

This kept database credentials separate from the application JAR and allowed connection settings to be managed independently of the application code.

The JDBC connection URL included `sslmode=require`, requiring an encrypted connection between the EC2-hosted application and the Neon PostgreSQL database.

## Lessons Learned

This deployment provided practical experience with several aspects of cloud application hosting:

- **Linux Server Administration:** Gained experience configuring an Amazon EC2 instance, managing application files, and using Linux commands to inspect services and troubleshoot issues.

- **Application Deployment and Service Management:** Learned to deploy a Spring Boot JAR, configure `systemd` services for automatic startup and restart behavior, and use `journalctl` to inspect application logs.

- **Networking and Reverse Proxies:** Gained a better understanding of how Cloudflare Tunnel and Nginx work together to provide external access to an application without directly exposing its application port. Also learned about the limitations of temporary Cloudflare Quick Tunnel URLs.