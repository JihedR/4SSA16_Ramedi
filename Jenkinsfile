pipeline {
    agent any
    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }
    environment {
        DOCKERHUB_USER = 'jihedr'
    }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build & Test Maven') {
            steps {
                dir('backend') { sh 'mvn clean package -DskipTests' }
            }
        }
        stage('Docker Build') {
            steps {
                dir('backend') { sh 'docker build -t backend-app:latest .' }
            }
        }
        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker tag backend-app:latest $DOCKERHUB_USER/backend-app:latest
                        docker push $DOCKERHUB_USER/backend-app:latest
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
                          -p 3306:3306 mysql:8.0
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
                    docker pull $DOCKERHUB_USER/backend-app:latest
                    docker run -d --name backend-app --network devops-net \
                      --restart on-failure \
                      -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/devopsdb?createDatabaseIfNotExist=true" \
                      -e SPRING_DATASOURCE_USERNAME=root \
                      -e SPRING_DATASOURCE_PASSWORD=root \
                      -p 8082:8080 $DOCKERHUB_USER/backend-app:latest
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
