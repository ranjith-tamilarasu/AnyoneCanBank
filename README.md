# AnyoneCanBank

A containerized banking application deployed on Kubernetes using Docker, JFrog Artifactory, Helm and NGINX Ingress.

## Project Overview

AnyoneCanBank is a full-stack banking application developed to demonstrate containerization and Kubernetes deployment practices.

**Application features**
- User authentication
- Customer management
- Bank account management
- Payment transactions
- Admin dashboard

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React 19, Vite 6 |
| Backend | Java 21, Spring Boot 3.5.8 |
| Database | PostgreSQL 16 |
| Containerization | Docker |
| Container Registry | JFrog Artifactory |
| Orchestration | Kubernetes (Kind) |
| Deployment Management | Helm |
| Ingress | NGINX Ingress Controller |

## Architecture

```text
                  Browser
                     |
                     v
             NGINX Ingress
                     |
          +----------+----------+
          |                     |
          v                     v
     Web Service           App Service
          |                     |
          v                     v
    React Frontend        Spring Boot API
                                |
                                v
                          PostgreSQL
```

## Kubernetes Deployment

The application is deployed on a local Kubernetes cluster created using Kind.

**Cluster configuration**
- Kubernetes cluster: Kind
- Cluster name: `anyonecanbank`
- Namespace: `anyonecanbank`
- Nodes: 1 control-plane and 1 worker

**Application components**

| Component | Kubernetes Resource |
|---|---|
| Frontend | Deployment and ClusterIP Service |
| Backend | Deployment and ClusterIP Service |
| Database | StatefulSet, Headless Service and PVC |
| External access | NGINX Ingress Controller |
| Registry authentication | Kubernetes ImagePullSecret |

## Container Images

Docker images are stored in a private JFrog Artifactory Docker repository.

- `anyonecanbank-app:1.0.0`
- `anyonecanbank-web:1.0.0`

Kubernetes uses an ImagePullSecret to authenticate with the private registry.

## Helm Deployment

Separate Helm charts are maintained for each application component:

```text
helm/
└── anyonecanbank/
    ├── App-backend/
    ├── PostgreSQL/
    └── Web-frontend/
```

```text
helm/
└── ingress-controller/
    ├── nginx-ingress/
```

The charts are packaged and stored in a JFrog OCI Helm repository.

Helm is used to manage application deployments and configuration within Kubernetes.

## Ingress Configuration

The NGINX Ingress Controller exposes the application through the configured hostname:

`http://acb.devops.myproject:30080/`

Routing rules:

| Path | Destination |
|---|---|
| `/` | Frontend Service |
| `/api` | Backend Service |

## Key Kubernetes Concepts Implemented

- Deployments and ReplicaSets
- Services and service discovery
- StatefulSets
- PersistentVolumeClaims
- Kubernetes Secrets
- Container image pull authentication
- Readiness and liveness probes
- Helm charts and releases
- Ingress routing
- Rolling updates
- CI/CD Pipelines

## Future Enhancements

- Monitoring and centralized logging
- Deployment to Azure Kubernetes Service (AKS)


## Project Objective

This project provides practical experience in containerization, Kubernetes administration, Helm-based deployments, private container registries and cloud-native application architecture.
