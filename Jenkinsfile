pipeline {
    agent any

    // 构建保留策略：只保留最近10次成功构建和5次失败构建
    options {
        buildDiscarder(logRotator(numToKeepStr: '10', artifactNumToKeepStr: '5'))
        disableConcurrentBuilds() // 禁止并发构建，避免资源竞争
        timeout(time: 30, unit: 'MINUTES') // 总超时30分钟
    }

    environment {
        // Git配置
        GITEE_REPO_URL = 'https://gitee.com/lucky-erp/erp_backend.git'
        GITEE_BRANCH = 'master'
        
        // Maven配置
        MAVEN = tool name: 'luckyMaven', type: 'maven'
        
        // Docker & Harbor配置
        HARBOR_ADDR = "192.168.137.129:1080"
        HARBOR_PROJECT = "erp"
        DOCKER_IMAGE_TAG = "${BUILD_NUMBER}"
        
        // K8s配置
        K8S_NAMESPACE = "lucky"
        CREDENTIALS_ID = "K8SConfig"
    }

    stages {
        // 阶段1：验证环境
        stage('Verify Environment') {
            steps {
                echo "===== 验证基础环境 ====="
                sh "docker --version"
                sh "git --version"
                sh "${MAVEN}/bin/mvn --version"
            }
        }

        // 阶段2：拉取代码
        stage('Checkout Code') {
            steps {
                echo "===== 从Gitee拉取 ${GITEE_BRANCH} 分支代码 ====="
                git(
                    url: "${GITEE_REPO_URL}",
                    branch: "${GITEE_BRANCH}",
                    credentialsId: 'GiteeNamePassw',
                    changelog: true,
                    poll: false
                )
            }
        }

        // 阶段3：Maven编译打包（一次编译，生成6个jar包）
        stage('Maven Build') {
            steps {
                echo "===== 开始Maven编译打包 ====="
                sh '${MAVEN}/bin/mvn clean package -DskipTests'
                
                // 验证所有jar包是否生成
                sh 'ls -lh erp-auth-center/target/*.jar'
                sh 'ls -lh erp-basic-data/target/*.jar'
                sh 'ls -lh erp-purchase/target/*.jar'
                sh 'ls -lh erp-sale/target/*.jar'
                sh 'ls -lh erp-inventory/target/*.jar'
                sh 'ls -lh erp-finance/target/*.jar'
            }
        }

        // 阶段4：并行构建Docker镜像并推送Harbor
        stage('Build & Push Docker Images') {
            parallel {
                // Auth服务
                stage('Auth Service') {
                    steps {
                        dir('erp-auth-center') {
                            script {
                                def imageName = "${HARBOR_ADDR}/${HARBOR_PROJECT}/erp-auth:${DOCKER_IMAGE_TAG}"
                                echo "构建镜像: ${imageName}"
                                
                                sh "docker build -f ../.docker/Dockerfile.auth -t ${imageName} ."
                                
                                withCredentials([usernamePassword(
                                    credentialsId: "HarborNamePassw",
                                    usernameVariable: "HARBOR_USER",
                                    passwordVariable: "HARBOR_PWD"
                                )]) {
                                    sh '''echo "$HARBOR_PWD" | docker login ${HARBOR_ADDR} -u ${HARBOR_USER} --password-stdin'''
                                    sh "docker push ${imageName}"
                                    sh "docker logout ${HARBOR_ADDR}"
                                }
                                
                                // 清理本地镜像
                                sh "docker rmi ${imageName}"
                            }
                        }
                    }
                }

                // Basic服务
                stage('Basic Service') {
                    steps {
                        dir('erp-basic-data') {
                            script {
                                def imageName = "${HARBOR_ADDR}/${HARBOR_PROJECT}/erp-basic:${DOCKER_IMAGE_TAG}"
                                echo "构建镜像: ${imageName}"
                                
                                sh "docker build -f ../.docker/Dockerfile.basic -t ${imageName} ."
                                
                                withCredentials([usernamePassword(
                                    credentialsId: "HarborNamePassw",
                                    usernameVariable: "HARBOR_USER",
                                    passwordVariable: "HARBOR_PWD"
                                )]) {
                                    sh '''echo "$HARBOR_PWD" | docker login ${HARBOR_ADDR} -u ${HARBOR_USER} --password-stdin'''
                                    sh "docker push ${imageName}"
                                    sh "docker logout ${HARBOR_ADDR}"
                                }
                                
                                sh "docker rmi ${imageName}"
                            }
                        }
                    }
                }

                // Purchase服务
                stage('Purchase Service') {
                    steps {
                        dir('erp-purchase') {
                            script {
                                def imageName = "${HARBOR_ADDR}/${HARBOR_PROJECT}/erp-purchase:${DOCKER_IMAGE_TAG}"
                                echo "构建镜像: ${imageName}"
                                
                                sh "docker build -f ../.docker/Dockerfile.purchase -t ${imageName} ."
                                
                                withCredentials([usernamePassword(
                                    credentialsId: "HarborNamePassw",
                                    usernameVariable: "HARBOR_USER",
                                    passwordVariable: "HARBOR_PWD"
                                )]) {
                                    sh '''echo "$HARBOR_PWD" | docker login ${HARBOR_ADDR} -u ${HARBOR_USER} --password-stdin'''
                                    sh "docker push ${imageName}"
                                    sh "docker logout ${HARBOR_ADDR}"
                                }
                                
                                sh "docker rmi ${imageName}"
                            }
                        }
                    }
                }

                // Sale服务
                stage('Sale Service') {
                    steps {
                        dir('erp-sale') {
                            script {
                                def imageName = "${HARBOR_ADDR}/${HARBOR_PROJECT}/erp-sale:${DOCKER_IMAGE_TAG}"
                                echo "构建镜像: ${imageName}"
                                
                                sh "docker build -f ../.docker/Dockerfile.sale -t ${imageName} ."
                                
                                withCredentials([usernamePassword(
                                    credentialsId: "HarborNamePassw",
                                    usernameVariable: "HARBOR_USER",
                                    passwordVariable: "HARBOR_PWD"
                                )]) {
                                    sh '''echo "$HARBOR_PWD" | docker login ${HARBOR_ADDR} -u ${HARBOR_USER} --password-stdin'''
                                    sh "docker push ${imageName}"
                                    sh "docker logout ${HARBOR_ADDR}"
                                }
                                
                                sh "docker rmi ${imageName}"
                            }
                        }
                    }
                }

                // Inventory服务
                stage('Inventory Service') {
                    steps {
                        dir('erp-inventory') {
                            script {
                                def imageName = "${HARBOR_ADDR}/${HARBOR_PROJECT}/erp-inventory:${DOCKER_IMAGE_TAG}"
                                echo "构建镜像: ${imageName}"
                                
                                sh "docker build -f ../.docker/Dockerfile.inventory -t ${imageName} ."
                                
                                withCredentials([usernamePassword(
                                    credentialsId: "HarborNamePassw",
                                    usernameVariable: "HARBOR_USER",
                                    passwordVariable: "HARBOR_PWD"
                                )]) {
                                    sh '''echo "$HARBOR_PWD" | docker login ${HARBOR_ADDR} -u ${HARBOR_USER} --password-stdin'''
                                    sh "docker push ${imageName}"
                                    sh "docker logout ${HARBOR_ADDR}"
                                }
                                
                                sh "docker rmi ${imageName}"
                            }
                        }
                    }
                }

                // Finance服务
                stage('Finance Service') {
                    steps {
                        dir('erp-finance') {
                            script {
                                def imageName = "${HARBOR_ADDR}/${HARBOR_PROJECT}/erp-finance:${DOCKER_IMAGE_TAG}"
                                echo "构建镜像: ${imageName}"
                                
                                sh "docker build -f ../.docker/Dockerfile.finance -t ${imageName} ."
                                
                                withCredentials([usernamePassword(
                                    credentialsId: "HarborNamePassw",
                                    usernameVariable: "HARBOR_USER",
                                    passwordVariable: "HARBOR_PWD"
                                )]) {
                                    sh '''echo "$HARBOR_PWD" | docker login ${HARBOR_ADDR} -u ${HARBOR_USER} --password-stdin'''
                                    sh "docker push ${imageName}"
                                    sh "docker logout ${HARBOR_ADDR}"
                                }
                                
                                sh "docker rmi ${imageName}"
                            }
                        }
                    }
                }
            }
        }

        // 阶段5：部署到K8s
        stage('Deploy to Kubernetes') {
            steps {
                echo "===== 开始部署到K8s集群 ====="
                
                withKubeConfig(credentialsId: "${CREDENTIALS_ID}") {
                    // 使用sed批量替换镜像版本（简单高效）
                    sh '''
                        sed -i "s|192.168.137.129:1080/erp/erp-auth:.*|192.168.137.129:1080/erp/erp-auth:${DOCKER_IMAGE_TAG}|g" .kube/deploy.yml
                        sed -i "s|192.168.137.129:1080/erp/erp-basic:.*|192.168.137.129:1080/erp/erp-basic:${DOCKER_IMAGE_TAG}|g" .kube/deploy.yml
                        sed -i "s|192.168.137.129:1080/erp/erp-purchase:.*|192.168.137.129:1080/erp/erp-purchase:${DOCKER_IMAGE_TAG}|g" .kube/deploy.yml
                        sed -i "s|192.168.137.129:1080/erp/erp-sale:.*|192.168.137.129:1080/erp/erp-sale:${DOCKER_IMAGE_TAG}|g" .kube/deploy.yml
                        sed -i "s|192.168.137.129:1080/erp/erp-inventory:.*|192.168.137.129:1080/erp/erp-inventory:${DOCKER_IMAGE_TAG}|g" .kube/deploy.yml
                        sed -i "s|192.168.137.129:1080/erp/erp-finance:.*|192.168.137.129:1080/erp/erp-finance:${DOCKER_IMAGE_TAG}|g" .kube/deploy.yml
                    '''
                    
                    echo "📦 镜像版本已更新为: ${DOCKER_IMAGE_TAG}"
                    
                    // 应用K8s配置（滚动更新）
                    sh "kubectl apply -f .kube/deploy.yml -n ${K8S_NAMESPACE}"
                    
                    echo "⏳ 等待服务滚动更新完成..."
                    
                    // 等待所有服务就绪（顺序执行，更稳定）
                    sh "kubectl rollout status deployment/erp-auth -n ${K8S_NAMESPACE} --timeout=300s"
                    sh "kubectl rollout status deployment/erp-basic -n ${K8S_NAMESPACE} --timeout=300s"
                    sh "kubectl rollout status deployment/erp-purchase -n ${K8S_NAMESPACE} --timeout=300s"
                    sh "kubectl rollout status deployment/erp-sale -n ${K8S_NAMESPACE} --timeout=300s"
                    sh "kubectl rollout status deployment/erp-inventory -n ${K8S_NAMESPACE} --timeout=300s"
                    sh "kubectl rollout status deployment/erp-finance -n ${K8S_NAMESPACE} --timeout=300s"
                    
                    echo "✅ 所有服务部署完成！"
                    
                    // 显示Pod状态
                    sh "kubectl get pods -n ${K8S_NAMESPACE} -l app | grep erp"
                }
            }
        }
    }

    post {
        success {
            echo "✅ 流水线执行成功！"
            echo "📦 镜像版本: ${DOCKER_IMAGE_TAG}"
            echo "🌐 Harbor地址: ${HARBOR_ADDR}/${HARBOR_PROJECT}"
            echo "☸️  K8s命名空间: ${K8S_NAMESPACE}"
        }
        failure {
            echo "❌ 流水线执行失败，请检查日志！"
        }
        always {
            echo "🔚 流水线执行结束，构建号: ${BUILD_NUMBER}"
            // 清理工作空间（可选）
            cleanWs()
        }
    }
}
