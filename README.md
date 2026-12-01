# DevOps-AppGestionDesProjets – Backend Spring Boot

Projet DevOps (ESPRIT, 4SSA9) : intégration et livraison continues avec Jenkins et Docker.

## Pipeline CI/CD (Jenkinsfile)

Git → Jenkins → Build & Test Maven → Docker Build → Docker Push → Déploiement MySQL → Déploiement backend-app → Vérification (logs)

| Stage | Commandes |
|---|---|
| Checkout Git | `git` |
| Build & Test Maven | `mvn clean package -DskipTests` |
| Docker Build | `docker build -t backend-app:latest .` |
| Docker Push | `docker login` (Credentials Jenkins `dockerhub`), `docker tag`, `docker push khoulod/backend-app:latest` (dépôt privé) |
| Déploiement MySQL | `docker network create devops-net`, `docker run -d --name mysql ... mysql:8.0` |
| Déploiement backend-app | `docker stop/rm backend-app`, `docker pull`, `docker run -d --name backend-app ...` |
| Vérification | `docker ps`, `docker logs backend-app` |

L'application est accessible sur http://localhost:8089 et MySQL sur le port 3307.
Test webhook - demo
