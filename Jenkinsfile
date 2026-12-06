pipeline {
    agent any

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk-amd64'
        PATH = "${JAVA_HOME}/bin:${env.PATH}"
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build') {
            steps { sh 'mvn clean compile' }
        }
        stage('Test') {
            steps { sh 'mvn test' }
            post {
                always { junit 'target/surefire-reports/*.xml' }
            }
        }
        stage('Package') {
            steps { sh 'mvn package -DskipTests' }
        }
        stage('Docker Build') {
            steps { sh 'docker build -t canteen-ordering:1.0 .' }
        }
        stage('Deploy') {
            steps { sh 'docker compose up -d' }
        }
        stage('Health Check') {
            steps {
                sh 'for i in $(seq 1 30); do curl -sf http://localhost:8085/actuator/health && exit 0; sleep 3; done; exit 1'
            }
        }
    }

    post {
        success { echo 'Deployed: app at http://localhost:8085' }
        failure { echo 'Pipeline failed. Check the stage that turned red.' }
    }
}
