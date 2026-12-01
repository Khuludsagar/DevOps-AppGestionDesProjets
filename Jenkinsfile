pipeline {
    agent any

    environment {
        IMAGE        = 'backend-app:latest'
        REGISTRY_IMG = 'khoulod/backend-app:latest'   // depot PRIVE sur Docker Hub
        NETWORK      = 'devops-net'
    }

    stages {
        stage('Checkout Git') {
            steps {
                git branch: 'main', url: 'https://github.com/Khuludsagar/DevOps-AppGestionDesProjets.git'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Tests Unitaires') {
            // Tests dynamiques : JUnit 5 + Mockito (+ couverture JaCoCo)
            steps {
                sh 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Tests Statiques') {
            // Analyse statique du code avec SonarQube
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn sonar:sonar'
                }
            }
        }

        stage('Quality Gate') {
            // Attend le verdict de SonarQube : le pipeline s'arrete si le Quality Gate echoue
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'USER', passwordVariable: 'PASS')]) {
                    sh '''
                        echo "$PASS" | docker login -u "$USER" --password-stdin
                        docker tag $IMAGE $REGISTRY_IMG
                        docker push $REGISTRY_IMG
                    '''
                }
            }
        }

        stage('Deploiement MySQL') {
            steps {
                sh '''
                    docker network create $NETWORK || true
                    if docker ps -a --format '{{.Names}}' | grep -qw mysql; then
                        docker start mysql
                    else
                        docker run -d --name mysql --network $NETWORK \
                          -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=test_db \
                          -p 3307:3306 -v mysql-data:/var/lib/mysql \
                          mysql:8.0
                    fi
                    for i in $(seq 1 40); do
                        docker exec mysql mysqladmin ping -uroot -proot --silent && break
                        sleep 3
                    done
                '''
            }
        }

        stage('Deploiement backend-app') {
            steps {
                sh '''
                    docker stop backend-app || true
                    docker rm backend-app || true
                    docker pull $REGISTRY_IMG
                    docker run -d --name backend-app --network $NETWORK -p 8089:8080 \
                      -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                      -e SPRING_DATASOURCE_USERNAME=root \
                      -e SPRING_DATASOURCE_PASSWORD=root \
                      $REGISTRY_IMG
                '''
            }
        }

        stage('Verification') {
            steps {
                sh '''
                    sleep 30
                    docker ps
                    docker logs backend-app
                '''
            }
        }
    }
}
