# DevOps-AppGestionDesProjets – Backend

Backend Spring Boot utilisé pour le homework DevOps « Création d'un Pipeline Jenkins avec Maven » (ESPRIT, 4SSA9).

Pipeline : Git → Jenkins → Checkout → Maven Compile → SUCCESS

- `Jenkinsfile` : stages **Checkout** et **Compile** (`mvn compile`)
- Déclenchements testés : manuel, périodique (toutes les 2 minutes), webhook GitHub
