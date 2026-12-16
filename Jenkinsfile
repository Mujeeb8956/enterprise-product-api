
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

        stage('Docker Build') {
            steps {
                sh '''
                    docker build --pull --no-cache \
                    -t enterprise-product-api:1.0.0 .
                '''
            }
        }

        stage('Trivy Image Security Scan') {
            steps {
                sh '''
                    export TMPDIR=/var/tmp/trivy-tmp

                    trivy --config "" \
                    --cache-dir /var/cache/trivy \
                    image \
                    --scanners vuln \
                    --severity HIGH,CRITICAL \
                    --exit-code 1 \
                    --no-progress \
                    --skip-version-check \
                    enterprise-product-api:1.0.0
                '''
            }
        }

        stage('Push Docker Image to Amazon ECR') {
            environment {
                AWS_REGION = 'ap-southeast-2'
                AWS_ACCOUNT_ID = '362457597883'
                ECR_REPOSITORY = 'enterprise-product-api'
                AWS_PROFILE = 'enterprise-terraform'
            }

            steps {
                sh '''
                    ECR_REGISTRY="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"

                    aws ecr get-login-password \
                        --region "$AWS_REGION" \
                        --profile "$AWS_PROFILE" |
                    docker login \
                        --username AWS \
                        --password-stdin "$ECR_REGISTRY"

                    docker tag enterprise-product-api:1.0.0 \
                        "$ECR_REGISTRY/$ECR_REPOSITORY:${BUILD_NUMBER}"

                    docker tag enterprise-product-api:1.0.0 \
                        "$ECR_REGISTRY/$ECR_REPOSITORY:latest"

                    docker push "$ECR_REGISTRY/$ECR_REPOSITORY:${BUILD_NUMBER}"

                    docker push "$ECR_REGISTRY/$ECR_REPOSITORY:latest"
                '''
            }
        }
    }

    post {
        success {
            echo 'Build, tests, SonarQube, Quality Gate, security scans, Docker build and ECR push completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the console output.'
        }
    }
}
