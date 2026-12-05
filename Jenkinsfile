// Optional (Week 6). Use a Freestyle job first; this is the bonus.
pipeline {
    agent any
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build')    { steps { sh 'mvn clean compile' } }
        stage('Test')     { steps { sh 'mvn test' } }
        stage('Package')  { steps { sh 'mvn package' } }
        stage('Docker Build') { steps { sh 'docker build -t canteen-ordering:1.0 .' } }
        stage('Deploy')   { steps { sh 'docker compose up -d --build' } }
    }
}
