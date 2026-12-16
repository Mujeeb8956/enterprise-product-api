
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

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Trivy Filesystem Security Scan') {
            steps {
                sh '''
                    trivy --config "" \
                    --cache-dir /var/cache/trivy \
                    fs \
                    --scanners vuln,secret \
                    --severity HIGH,CRITICAL \
                    --no-progress \
                    --skip-version-check .
                '''
            }
        }
    }

    post {
        success {
            echo 'Build, tests, SonarQube analysis, Quality Gate and Trivy scan completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the console output.'
        }
    }
}
