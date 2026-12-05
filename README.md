# Canteen Food Ordering and Order Tracking System

Spring Boot + H2 app: view menu, place an order (bill auto-calculated), track status PLACED -> PREPARING -> READY.

## DevOps flow
Ubuntu VM -> Git/GitHub -> Maven -> Jenkins -> Docker -> Docker Compose

## 1. Linux (Week 1) - run on Ubuntu
    sudo apt update
    sudo apt install -y openjdk-17-jdk maven git docker.io docker-compose-v2
    sudo usermod -aG docker $USER      # then log out and back in

## 2. Git (Week 2)
    cd canteen-ordering
    git init
    git add .
    git commit -m "Initial commit: canteen ordering system"
    git branch -M main
    git remote add origin https://github.com/<your-username>/canteen-ordering.git
    git push -u origin main
(Create the empty repo on GitHub first. Use a personal access token as the password.)

## 3. Maven (Week 4)
    mvn clean
    mvn compile
    mvn package          # creates target/canteen-ordering-1.0.0.jar
    java -jar target/canteen-ordering-1.0.0.jar     # open http://localhost:8080

## 4. Docker (Week 7)
    docker build -t canteen-ordering:1.0 .
    docker run -d -p 8080:8080 --name canteen-app canteen-ordering:1.0
    docker ps
    docker stop canteen-app && docker rm canteen-app

## 5. Docker Compose (Week 8)
    mvn package
    docker compose up -d --build
    docker compose down

## 6. Jenkins (Week 5)
Install:
    sudo apt install -y fontconfig openjdk-17-jre curl
    sudo wget -O /usr/share/keyrings/jenkins-keyring.asc https://pkg.jenkins.io/debian-stable/jenkins.io-2023.key
    echo "deb [signed-by=/usr/share/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/" | sudo tee /etc/apt/sources.list.d/jenkins.list
    sudo apt update && sudo apt install -y jenkins
    sudo usermod -aG docker jenkins && sudo systemctl restart jenkins
Open http://localhost:8080 (if the app is also running, the port clashes: stop the app first, or change Jenkins port in /etc/default/jenkins to 9090).
Get the admin password: sudo cat /var/lib/jenkins/secrets/initialAdminPassword
Install suggested plugins, then in Manage Jenkins -> Tools add JDK 17 and Maven (or rely on the system ones).

Freestyle job:
1. New Item -> Freestyle project -> name: canteen-build
2. Source Code Management -> Git -> your GitHub repo URL, branch */main
3. Build Steps -> Execute shell:
       mvn clean package
       docker build -t canteen-ordering:1.0 .
       docker rm -f canteen-app || true
       docker run -d -p 8081:8080 --name canteen-app canteen-ordering:1.0
4. Save -> Build Now -> app opens at http://localhost:8081

Optional (Week 6): New Item -> Pipeline -> "Pipeline script from SCM" -> uses the Jenkinsfile in this repo.
