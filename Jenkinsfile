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
    }
}
