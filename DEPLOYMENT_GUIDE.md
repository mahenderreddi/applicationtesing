# 🚀 End-to-End Deployment Guide
## Spring Boot → GitHub Actions → Docker Hub → AWS EC2

---

## What We Built

```
You push code to GitHub (main branch)
        ↓
GitHub Actions automatically:
  1. Runs your tests
  2. Builds the JAR
  3. Builds a Docker image
  4. Pushes image to Docker Hub
  5. SSHs into your EC2 and runs the new container
        ↓
Your app is live at: http://YOUR-EC2-IP:8080/api/employees
```

---

## STEP 1 — Create a Docker Hub Account (Free)

1. Go to https://hub.docker.com
2. Click **Sign Up** → create a free account
3. Remember your **username** and **password** — you'll need them soon

---

## STEP 2 — Launch an AWS EC2 Instance (Free Tier)

1. Go to https://aws.amazon.com → Sign In → Go to **EC2**
2. Click **Launch Instance**
3. Fill in these settings:
   - **Name**: `applicationtesting-server`
   - **AMI (Operating System)**: Select **Amazon Linux 2023 AMI** (Free tier eligible)
   - **Instance type**: `t2.micro` (Free tier eligible)
   - **Key pair**: Click **Create new key pair**
     - Name: `applicationtesting-key`
     - Type: RSA
     - Format: `.pem`
     - Click **Create key pair** → it downloads `applicationtesting-key.pem` to your computer
     - ⚠️ SAVE THIS FILE — you cannot download it again!
   - **Network settings (Security Group)**:
     - Allow **SSH** (port 22) — Source: My IP
     - Click **Add security group rule** → Add **Custom TCP** port **8080** → Source: **Anywhere (0.0.0.0/0)**
4. Click **Launch Instance**
5. Wait 1-2 minutes for it to start
6. Click on your instance → copy the **Public IPv4 address** (example: `3.91.23.45`)

---

## STEP 3 — Install Docker on EC2

1. Open your terminal (Command Prompt or PowerShell on Windows)
2. Navigate to where your `.pem` file was downloaded:
   ```
   cd C:\Users\13024\Downloads
   ```
3. SSH into your EC2:
   ```
   ssh -i applicationtesting-key.pem ec2-user@YOUR-EC2-IP
   ```
   Replace `YOUR-EC2-IP` with your actual IP from Step 2.
   If it asks "Are you sure you want to continue?" → type `yes`

4. Once inside EC2, run these commands one by one:
   ```bash
   # Update the system
   sudo yum update -y
   
   # Install Docker
   sudo yum install docker -y
   
   # Start Docker service
   sudo service docker start
   
   # Allow ec2-user to run docker without sudo
   sudo usermod -a -G docker ec2-user
   
   # Logout and log back in for the group change to take effect
   exit
   ```

5. SSH back in:
   ```
   ssh -i applicationtesting-key.pem ec2-user@YOUR-EC2-IP
   ```

6. Verify Docker works:
   ```bash
   docker --version
   # Should print: Docker version 24.x.x
   ```

---

## STEP 4 — Add Secrets to GitHub

GitHub Actions needs passwords and keys to do its job. We store them as **Secrets** (encrypted, never visible in logs).

1. Go to your GitHub repo: https://github.com/mahenderreddi/applicationtesing
2. Click **Settings** → **Secrets and variables** → **Actions**
3. Click **New repository secret** and add each of these:

| Secret Name | Value |
|---|---|
| `DOCKER_USERNAME` | Your Docker Hub username |
| `DOCKER_PASSWORD` | Your Docker Hub password |
| `EC2_HOST` | Your EC2 public IP (e.g., `3.91.23.45`) |
| `EC2_USER` | `ec2-user` |
| `EC2_SSH_KEY` | Contents of your `.pem` file (see below) |

**How to get the EC2_SSH_KEY value:**
Open PowerShell and run:
```powershell
Get-Content C:\Users\13024\Downloads\applicationtesting-key.pem
```
Copy the entire output (including `-----BEGIN RSA PRIVATE KEY-----` and `-----END RSA PRIVATE KEY-----`) and paste it as the secret value.

---

## STEP 5 — Push Code to GitHub (main branch)

Currently your code is on branch `feature/add-allapi`. We need to push to `main` to trigger the pipeline.

Open IntelliJ Terminal (or any terminal) and run:

```bash
cd C:\Users\13024\Downloads\applicationtesting\applicationtesting

# Create main branch from current branch
git checkout -b main

# Add new deployment files
git add Dockerfile
git add .github/

# Commit
git commit -m "Add Dockerfile and GitHub Actions CI/CD pipeline"

# Push to GitHub
git push origin main
```

---

## STEP 6 — Watch the Pipeline Run 🎉

1. Go to: https://github.com/mahenderreddi/applicationtesing/actions
2. You'll see your pipeline running with 3 jobs:
   - ✅ **Build & Test** — compiles and runs tests
   - ✅ **Docker Build & Push** — builds Docker image and pushes to Docker Hub
   - ✅ **Deploy to EC2** — SSHs into your server and starts the container
3. Each job shows green ✅ when it passes

**Total time: ~3-5 minutes**

---

## STEP 7 — Test Your Live API

Once the pipeline is green, your API is live! Test it:

**Get all employees:**
```
GET http://YOUR-EC2-IP:8080/api/employees
```

**Create an employee:**
```
POST http://YOUR-EC2-IP:8080/api/employees
Content-Type: application/json

{
  "id": 1,
  "name": "Mahi",
  "email": "mahi@example.com",
  "salary": 75000,
  "department": "Engineering"
}
```

You can test using:
- Browser (for GET requests)
- Postman
- IntelliJ HTTP Client

---

## How Future Deployments Work (The Magic!)

After this setup, every time you:
1. Make a code change in IntelliJ
2. Run `git push origin main`

The entire pipeline runs automatically — your EC2 gets the new version in ~5 minutes, with ZERO manual steps.

---

## Troubleshooting

**Pipeline fails at "Run Tests"?**
→ Your tests are failing. Fix the code first, then push again.

**Pipeline fails at "Docker Push"?**
→ Check DOCKER_USERNAME and DOCKER_PASSWORD secrets are correct.

**Pipeline fails at "Deploy to EC2"?**
→ Check EC2_HOST (IP address) and EC2_SSH_KEY are correct.
→ Make sure port 22 is open in your EC2 Security Group.

**Can't reach the app on port 8080?**
→ Make sure port 8080 is open in your EC2 Security Group (Step 2).
→ Check Docker is running on EC2: `docker ps`

---

## What You Now Have (Company-Level Setup!)

| Component | What it does |
|---|---|
| **GitHub** | Stores your code, hosts the pipeline |
| **GitHub Actions** | Automatically builds and deploys on every push |
| **Docker Hub** | Stores your Docker images (like a warehouse) |
| **Docker** | Packages your app so it runs the same everywhere |
| **AWS EC2** | The virtual server where your app runs |
| **GitHub Secrets** | Secure storage for passwords/keys |
