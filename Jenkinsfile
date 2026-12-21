pipeline {
    agent any

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        skipStagesAfterUnstable()
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-amazon-corretto.x86_64'
        IMAGE_NAME = 'shopcalc-120'
        APP_PORT = '8120'
        REG_NO = '120'
    }

    stages {
        stage('Build') {
            steps {
                checkout scm
                sh 'date -Is; mvn -B -ntp clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'date -Is; mvn -B -ntp test'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'date -Is; mvn -B -ntp -DskipTests package'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Image Build') {
            steps {
                sh '''
                    set -eu
                    date -Is
                    docker build --label "org.shopcalc.project=$IMAGE_NAME" -t "$IMAGE_NAME:$BUILD_NUMBER" .
                    docker image ls "$IMAGE_NAME"
                '''
            }
        }

        stage('Manual Approval') {
            steps {
                echo "Build #${BUILD_NUMBER} is ready for deployment."
                timeout(time: 5, unit: 'MINUTES') {
                    input message: "Deploy ShopCalc build #${BUILD_NUMBER}?", ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    set -eu
                    date -Is
                    if docker container inspect "$IMAGE_NAME" >/dev/null 2>&1; then
                        docker rm -f "$IMAGE_NAME"
                    fi
                    docker run -d --name "$IMAGE_NAME" -p "$APP_PORT:8080" -e REG_NO="$REG_NO" "$IMAGE_NAME:$BUILD_NUMBER"
                    docker ps --filter "name=$IMAGE_NAME"
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    set -eu
                    date -Is
                    base_url="http://127.0.0.1:$APP_PORT"

                    # Wait for the Java HTTP server to be ready, including connection resets.
                    attempt=1
                    until health=$(curl -fsS --connect-timeout 2 --max-time 3 "$base_url/health") && [ "$health" = "OK" ]; do
                        if [ "$attempt" -ge 15 ]; then
                            echo "Health check FAILED after 15 attempts"
                            docker logs --tail 30 "$IMAGE_NAME" || true
                            exit 1
                        fi
                        echo "Waiting for ShopCalc startup (attempt $attempt/15)"
                        sleep 2
                        attempt=$((attempt + 1))
                    done
                    echo "Health check PASSED: $health"

                    check_score() {
                        actual=$(curl -fsS --max-time 5 "$base_url/score?x=$1")
                        printf 'score(%s): expected=%s, actual=%s\n' "$1" "$2" "$actual"
                        if [ "$actual" != "$2" ]; then
                            echo "Smoke test FAILED for x=$1"
                            exit 1
                        fi
                    }

                    check_score 5 28
                    check_score 10 53
                    echo "Both smoke tests PASSED"
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: ShopCalc build #${BUILD_NUMBER} deployed and verified."
        }
        failure {
            echo "FAILURE: ShopCalc build #${BUILD_NUMBER} failed. Check the stage and console output."
        }
        aborted {
            echo "ABORTED: ShopCalc build #${BUILD_NUMBER} did not complete."
        }
        always {
            sh 'date -Is; docker image prune -a -f --filter "label=org.shopcalc.project=$IMAGE_NAME"'
        }
    }
}
