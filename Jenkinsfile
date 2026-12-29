pipeline {
    agent any
    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }
    triggers {
        githubPush()
    }
    environment {
        IMAGE = 'jihedr/ramedijihed-4ssa16-gestiondesprojets'
        TAG = "${BUILD_NUMBER}"
        SONAR_URL = 'http://localhost:9000'
    }
    stages {
        stage('Checkout Git') {
            steps { checkout scm }
        }
        stage('Build Maven') {
            steps {
                dir('backend') { sh 'mvn -B clean compile' }
            }
        }
        stage('Tests unitaires') {
            steps {
                dir('backend') { sh 'mvn -B test' }
            }
        }
        stage('Qualite de code SonarQube') {
            steps {
                withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                    dir('backend') {
                        sh '''
                            mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar \
                              -Dsonar.host.url=$SONAR_URL \
                              -Dsonar.login=$SONAR_TOKEN \
                              -Dsonar.projectKey=gestiondesprojets \
                              -Dsonar.qualitygate.wait=true
                        '''
                    }
                }
            }
        }
        stage('Build Image Docker') {
            steps {
                dir('backend') {
                    sh 'mvn -B package -DskipTests'
                    sh 'docker build -t $IMAGE:$TAG -t $IMAGE:latest .'
                }
            }
        }
        stage('Push Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker push $IMAGE:$TAG
                        docker push $IMAGE:latest
                    '''
                }
            }
        }
        stage('Deploy Kubernetes') {
            steps {
                // mysql-secret is created by hand in the cluster, never stored in Git
                sh '''
                    kubectl apply -f k8s-app/namespace.yaml
                    kubectl get secret mysql-secret -n devops
                    kubectl apply -f k8s-app/mysql/
                    kubectl rollout status deployment/mysql -n devops --timeout=300s
                    kubectl apply -f k8s-app/backend/configmap.yaml -f k8s-app/backend/service.yaml
                    sed "s#image: spring-backend:1.0#image: $IMAGE:$TAG#" k8s-app/backend/deployment.yaml | kubectl apply -f -
                    kubectl apply -f k8s-app/frontend/
                    kubectl rollout status deployment/spring-backend -n devops --timeout=600s
                    kubectl rollout status deployment/frontend -n devops --timeout=600s
                '''
            }
        }
        stage('Test de l app') {
            steps {
                sh '''
                    kubectl get all,pv,pvc -n devops
                    kubectl port-forward service/spring-backend 18081:8080 -n devops > /dev/null 2>&1 &
                    PF=$!
                    trap "kill $PF" EXIT
                    curl --fail --silent --show-error --retry 10 --retry-delay 3 --retry-connrefused http://localhost:18081/entreprise/all
                '''
            }
        }
    }
    post {
        always { sh 'docker logout || true' }
    }
}
