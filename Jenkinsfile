pipeline {
    agent { label 'registro-local' }
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }
    parameters {
        booleanParam(name: 'SONAR', defaultValue: false, description: 'Analisar os dois serviços no SonarQube local')
        booleanParam(name: 'PUBLISH', defaultValue: false, description: 'Publicar no Registry local')
        booleanParam(name: 'DEPLOY', defaultValue: false, description: 'Implantar no Minikube registration')
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script {
                    env.IMAGE_TAG = sh(script: 'git rev-parse --short=12 HEAD', returnStdout: true).trim()
                }
            }
        }
        stage('Configuração') {
            steps {
                sh 'bash scripts/check.sh'
            }
        }
        stage('Verificar APIs') {
            steps {
                sh '(cd user-service && ./mvnw -B -ntp clean verify)'
                sh '(cd notification-service && ../user-service/mvnw -f pom.xml -B -ntp clean verify)'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '*-service/target/*-reports/TEST-*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: '*-service/target/site/jacoco/**'
                }
            }
        }
        stage('Verificar interface') {
            steps {
                dir('frontend') {
                    sh 'npm ci --no-audit --no-fund'
                    sh 'npm test'
                    sh 'npm run build'
                }
            }
        }
        stage('SonarQube') {
            when { expression { params.SONAR } }
            steps {
                withCredentials([string(credentialsId: 'sonar-lab', variable: 'SONAR_TOKEN')]) {
                    sh 'bash scripts/sonar.sh'
                }
            }
        }
        stage('Imagens') {
            steps {
                sh 'bash scripts/images.sh "$IMAGE_TAG"'
            }
        }
        stage('Registry local') {
            when { expression { params.PUBLISH } }
            steps {
                sh 'bash scripts/publish.sh "$IMAGE_TAG"'
            }
        }
        stage('Minikube') {
            when { expression { params.DEPLOY } }
            steps {
                sh 'bash scripts/deploy.sh "$IMAGE_TAG"'
                sh 'bash scripts/cluster-smoke.sh'
            }
        }
    }
}
