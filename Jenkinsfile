pipeline {
    agent any

    environment {
        // --- UPDATE THESE ---
        DOCKERHUB_USERNAME    = 'tahabenattaia'
        DOCKER_IMAGE          = "${DOCKERHUB_USERNAME}/clinic-rendez-vous"
        SONAR_PROJECT_KEY     = 'clinic-rendez-vous'
        // --------------------

        DOCKER_TAG            = "${env.BUILD_NUMBER}"
        DOCKERHUB_CREDENTIALS = credentials('dockerhub-credentials') // Jenkins credential ID
    }

    tools {
        maven 'Maven-3.9'   // must match the name configured in Jenkins Global Tools
        jdk   'JDK-17'      // must match the name configured in Jenkins Global Tools
    }

    triggers {
        // Triggered by GitHub webhook (see setup below).
        // Falls back to polling every 5 minutes if webhook is not configured.
        githubPush()
        pollSCM('H/5 * * * *')
    }

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {

        // ── 1. SOURCE ────────────────────────────────────────────────────────
        stage('Checkout') {
            // Only run the full pipeline on the master branch
            when {
                branch 'master'
            }
            steps {
                checkout scm
                echo "Building branch: ${env.BRANCH_NAME ?: 'unknown'}"
            }
        }

        // ── 2. BUILD ─────────────────────────────────────────────────────────
        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests -B -q'
            }
            post {
                success { echo 'Build successful.' }
            }
        }

        // ── 3. UNIT TESTS ────────────────────────────────────────────────────
        stage('Unit Tests') {
            steps {
                sh 'mvn test -B'
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: '**/target/surefire-reports/*.xml'
                }
            }
        }

        // ── 4. SONARQUBE ANALYSIS + QUALITY GATE ─────────────────────────────
        stage('SonarQube Analysis') {
            steps {
                // 'SonarQube' must match the server name in
                // Manage Jenkins → Configure System → SonarQube servers
                // -Dsonar.qualitygate.wait=true makes Maven poll SonarQube
                // directly — no Jenkins webhook needed.
                withSonarQubeEnv('SonarQube') {
                    sh """
                        mvn sonar:sonar \
                            -Dsonar.projectKey=${SONAR_PROJECT_KEY} \
                            -Dsonar.projectName='Clinic Rendez-Vous Service' \
                            -Dsonar.qualitygate.wait=true \
                            -Dsonar.qualitygate.timeout=300 \
                            -B -q
                    """
                }
            }
        }

        // ── 6. BUILD DOCKER IMAGE ────────────────────────────────────────────
        stage('Build Docker Image') {
            steps {
                sh "docker build -t ${DOCKER_IMAGE}:${DOCKER_TAG} -t ${DOCKER_IMAGE}:latest ."
            }
        }

        // ── 7. TRIVY CONTAINER SCAN ──────────────────────────────────────────
        stage('Trivy Scan') {
            steps {
                // --scanners vuln   → vulnerability only, skip secret scanning (much faster)
                // --timeout 20m     → allows time for first-run Java DB download (~250 MB)
                // trivy-db-cache volume persists the DB; subsequent runs take seconds
                sh """
                    docker run --rm \
                        -v /var/run/docker.sock:/var/run/docker.sock \
                        -v trivy-db-cache:/root/.cache/trivy \
                        aquasec/trivy:latest image \
                            --exit-code 0 \
                            --severity CRITICAL \
                            --no-progress \
                            --format table \
                            --scanners vuln \
                            --timeout 20m \
                            ${DOCKER_IMAGE}:${DOCKER_TAG}
                """
            }
            post {
                failure {
                    echo 'Trivy found CRITICAL vulnerabilities. Review the report above.'
                }
            }
        }

        // ── 8. PUSH TO DOCKERHUB ─────────────────────────────────────────────
        stage('Push to DockerHub') {
            steps {
                sh "echo '${DOCKERHUB_CREDENTIALS_PSW}' | docker login -u '${DOCKERHUB_CREDENTIALS_USR}' --password-stdin"
                sh "docker push ${DOCKER_IMAGE}:${DOCKER_TAG}"
                sh "docker push ${DOCKER_IMAGE}:latest"
            }
        }
    }

    // ── POST ACTIONS ─────────────────────────────────────────────────────────
    post {
        always {
            // Clean up local images to save disk space
            sh "docker logout || true"
            sh "docker rmi ${DOCKER_IMAGE}:${DOCKER_TAG} ${DOCKER_IMAGE}:latest || true"
            cleanWs()
        }
        success {
            echo "Pipeline completed successfully. Image pushed: ${DOCKER_IMAGE}:${DOCKER_TAG}"
        }
        failure {
            echo "Pipeline FAILED at stage: ${env.STAGE_NAME}"
        }
    }
}
