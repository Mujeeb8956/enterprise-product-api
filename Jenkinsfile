
pipeline {
    agent any

    options {
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build, Test and SonarQube Analysis') {
            steps {
                sh 'java -version'
                sh 'mvn -version'

                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn -B clean verify \
                        org.sonarsource.scanner.maven:sonar-maven-plugin:5.2.0.4988:sonar \
                        -Dsonar.projectKey=enterprise-product-api \
                        -Dsonar.projectName="Enterprise Product API"
                    '''
                }
            }

            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'target/surefire-reports/*.xml'
                }
            }
        }
    }

    post {
        success {
            echo 'Build, tests and SonarQube analysis completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the console output.'
        }
    }
}
