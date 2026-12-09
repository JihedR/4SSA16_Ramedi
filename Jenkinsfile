pipeline {
    agent any
    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }
    environment {
        DOCKERHUB_USER = 'jihedr'
        IMAGE = 'jihedr/ramedijihed-4ssa16-gestiondesprojets'
    }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build Maven') {
            steps {
                dir('backend') { sh 'mvn clean package -DskipTests' }
            }
        }
        stage('SonarQube') {
            steps {
                catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE') {
                    withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                        dir('backend') {
                            sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.login=$SONAR_TOKEN -Dsonar.projectKey=gestiondesprojets'
                        }
                    }
                }
            }
        }
        stage('Docker Build') {
            steps {
                dir('backend') { sh 'docker build -t $IMAGE:latest .' }
            }
        }
        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker push $IMAGE:latest
                    '''
                }
            }
        }
        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network create devops-net || true
                    if [ -z "$(docker ps -aq -f name=^mysql$)" ]; then
                        docker run -d --name mysql --network devops-net \
                          -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=devopsdb \
                          -p 3307:3306 mysql:8.0
                        sleep 40
                    else
                        docker start mysql || true
                    fi
                '''
            }
        }
        stage('Deploy backend-app') {
            steps {
                sh '''
                    docker stop backend-app || true
                    docker rm backend-app || true
                    docker run -d --name backend-app --network devops-net \
                      --restart on-failure \
                      -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/devopsdb?createDatabaseIfNotExist=true" \
                      -e SPRING_DATASOURCE_USERNAME=root \
                      -e SPRING_DATASOURCE_PASSWORD=root \
                      -p 8082:8080 $IMAGE:latest
                '''
            }
        }
        stage('Verification') {
            steps {
                sh '''
                    sleep 25
                    docker ps
                    docker logs backend-app
                '''
            }
        }
    }
}
