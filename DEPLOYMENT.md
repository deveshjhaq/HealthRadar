# HealthRadar Deployment Guide

This guide provides comprehensive instructions for deploying the HealthRadar application in various environments.

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Local Development Deployment](#local-development-deployment)
3. [Production Deployment Options](#production-deployment-options)
4. [Docker Deployment](#docker-deployment)
5. [Cloud Deployment](#cloud-deployment)
6. [Environment Configuration](#environment-configuration)
7. [Database Setup](#database-setup)
8. [Security Considerations](#security-considerations)
9. [Monitoring and Maintenance](#monitoring-and-maintenance)
10. [Troubleshooting](#troubleshooting)

## Prerequisites

### System Requirements
- **Operating System**: Linux (Ubuntu 20.04+), macOS, or Windows with WSL2
- **Python**: 3.8 or higher
- **Node.js**: 16.x or higher
- **MongoDB**: 4.4 or higher
- **RAM**: Minimum 2GB (4GB recommended for production)
- **Disk Space**: Minimum 10GB free space
- **Network**: Stable internet connection for external services

### Required Accounts and API Keys
1. **MongoDB**: Database hosting (MongoDB Atlas or self-hosted)
2. **Cashfree**: Payment gateway account (https://www.cashfree.com/)
3. **Fast2SMS**: SMS service account (https://www.fast2sms.com/)
4. **Cloudinary**: Image/document storage (optional, https://cloudinary.com/)
5. **Domain Name**: For production deployment (optional)
6. **SSL Certificate**: For HTTPS (Let's Encrypt recommended)

## Local Development Deployment

### Step 1: Clone the Repository
\`\`\`bash
git clone https://github.com/deveshjhaq/HealthRadar.git
cd HealthRadar
\`\`\`

### Step 2: MongoDB Setup (Local)
\`\`\`bash
# Install MongoDB (Ubuntu/Debian)
sudo apt-get update
sudo apt-get install -y mongodb

# Start MongoDB service
sudo systemctl start mongodb
sudo systemctl enable mongodb

# Verify MongoDB is running
sudo systemctl status mongodb

# Create database and user
mongo
> use healthradar
> db.createUser({
    user: "healthradar_user",
    pwd: "your_secure_password",
    roles: [{ role: "readWrite", db: "healthradar" }]
  })
> exit
\`\`\`

For macOS:
\`\`\`bash
# Install MongoDB using Homebrew
brew tap mongodb/brew
brew install mongodb-community@6.0

# Start MongoDB
brew services start mongodb-community@6.0
\`\`\`

For Windows:
- Download and install MongoDB from https://www.mongodb.com/try/download/community
- Follow the installation wizard
- Start MongoDB as a service

### Step 3: Backend Setup
\`\`\`bash
cd backend

# Create virtual environment
python -m venv venv

# Activate virtual environment
# On Linux/macOS:
source venv/bin/activate
# On Windows:
venv\\Scripts\\activate

# Install dependencies
pip install -r requirements.txt

# Create .env file
cat > .env << EOL
MONGO_URL=mongodb://healthradar_user:your_secure_password@localhost:27017/healthradar
DB_NAME=healthradar
JWT_SECRET=$(openssl rand -hex 32)
JWT_EXPIRATION_HOURS=72
CORS_ORIGINS=http://localhost:3000
APP_URL=http://localhost:8000
CASHFREE_APP_ID=your_cashfree_app_id
CASHFREE_SECRET_KEY=your_cashfree_secret_key
CASHFREE_ENV=TEST
FAST2SMS_API_KEY=your_fast2sms_api_key
CLOUDINARY_CLOUD_NAME=
CLOUDINARY_API_KEY=
CLOUDINARY_API_SECRET=
EOL

# Start the backend server
uvicorn server:app --reload --host 0.0.0.0 --port 8000
\`\`\`

### Step 4: Frontend Setup
\`\`\`bash
# Open a new terminal
cd frontend

# Install dependencies
npm install

# Create .env file
cat > .env << EOL
REACT_APP_API_URL=http://localhost:8000/api
REACT_APP_ENABLE_VISUAL_EDITS=false
EOL

# Start the development server
npm start
\`\`\`

### Step 5: Verify Installation
- Frontend: http://localhost:3000
- Backend API: http://localhost:8000
- API Documentation: http://localhost:8000/docs

## Production Deployment Options

### Option 1: Traditional VPS/Server Deployment

#### Requirements
- Ubuntu 20.04+ server
- Root or sudo access
- Static IP address or domain name

#### Step 1: Server Setup
\`\`\`bash
# Update system
sudo apt-get update && sudo apt-get upgrade -y

# Install required packages
sudo apt-get install -y python3-pip python3-venv nginx mongodb certbot python3-certbot-nginx nodejs npm

# Install Node.js 18 (LTS)
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs

# Install PM2 for process management
sudo npm install -g pm2
\`\`\`

#### Step 2: Deploy Backend
\`\`\`bash
# Create application user
sudo useradd -m -s /bin/bash healthradar
sudo su - healthradar

# Clone repository
git clone https://github.com/deveshjhaq/HealthRadar.git
cd HealthRadar/backend

# Create virtual environment
python3 -m venv venv
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Create production .env file
nano .env
# Add all production environment variables

# Create PM2 ecosystem file
cat > ecosystem.config.js << EOL
module.exports = {
  apps: [{
    name: 'healthradar-backend',
    script: 'venv/bin/uvicorn',
    args: 'server:app --host 0.0.0.0 --port 8000',
    cwd: '/home/healthradar/HealthRadar/backend',
    instances: 2,
    exec_mode: 'cluster',
    env: {
      NODE_ENV: 'production'
    }
  }]
}
EOL

# Start backend with PM2
pm2 start ecosystem.config.js
pm2 save
pm2 startup
\`\`\`

#### Step 3: Deploy Frontend
\`\`\`bash
cd /home/healthradar/HealthRadar/frontend

# Create production .env file
cat > .env << EOL
REACT_APP_API_URL=https://yourdomain.com/api
REACT_APP_ENABLE_VISUAL_EDITS=false
EOL

# Build for production
npm install
npm run build

# The build output will be in the 'build' directory
\`\`\`

#### Step 4: Configure Nginx
\`\`\`bash
sudo nano /etc/nginx/sites-available/healthradar
\`\`\`

Add the following configuration:
\`\`\`nginx
server {
    listen 80;
    server_name yourdomain.com www.yourdomain.com;

    # Frontend
    location / {
        root /home/healthradar/HealthRadar/frontend/build;
        try_files $uri $uri/ /index.html;
    }

    # Backend API
    location /api {
        proxy_pass http://localhost:8000/api;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Backend docs
    location /docs {
        proxy_pass http://localhost:8000/docs;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }

    # File uploads size limit
    client_max_body_size 50M;
}
\`\`\`

Enable the site:
\`\`\`bash
sudo ln -s /etc/nginx/sites-available/healthradar /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
\`\`\`

#### Step 5: Setup SSL with Let's Encrypt
\`\`\`bash
sudo certbot --nginx -d yourdomain.com -d www.yourdomain.com
\`\`\`

Follow the prompts and Certbot will automatically configure SSL.

#### Step 6: Setup Firewall
\`\`\`bash
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable
\`\`\`

### Option 2: Docker Deployment

#### Create Dockerfile for Backend
\`\`\`dockerfile
# backend/Dockerfile
FROM python:3.10-slim

WORKDIR /app

# Install dependencies
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Copy application code
COPY . .

# Create upload directories
RUN mkdir -p /app/uploads/documents /app/uploads/prescriptions /app/uploads/reports /app/uploads/profiles

# Expose port
EXPOSE 8000

# Run the application
CMD ["uvicorn", "server:app", "--host", "0.0.0.0", "--port", "8000"]
\`\`\`

#### Create Dockerfile for Frontend
\`\`\`dockerfile
# frontend/Dockerfile
FROM node:18-alpine as build

WORKDIR /app

# Install dependencies
COPY package*.json ./
RUN npm ci

# Copy application code
COPY . .

# Build the application
RUN npm run build

# Production stage
FROM nginx:alpine

# Copy built assets from build stage
COPY --from=build /app/build /usr/share/nginx/html

# Copy nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
\`\`\`

#### Create docker-compose.yml
\`\`\`yaml
version: '3.8'

services:
  mongodb:
    image: mongo:6.0
    container_name: healthradar-mongodb
    restart: unless-stopped
    environment:
      MONGO_INITDB_ROOT_USERNAME: admin
      MONGO_INITDB_ROOT_PASSWORD: your_secure_password
      MONGO_INITDB_DATABASE: healthradar
    volumes:
      - mongodb_data:/data/db
    ports:
      - "27017:27017"
    networks:
      - healthradar-network

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: healthradar-backend
    restart: unless-stopped
    environment:
      - MONGO_URL=mongodb://admin:your_secure_password@mongodb:27017/healthradar?authSource=admin
      - DB_NAME=healthradar
      - JWT_SECRET=your_jwt_secret_here
      - CORS_ORIGINS=http://localhost,https://yourdomain.com
      - APP_URL=https://yourdomain.com
      - CASHFREE_APP_ID=your_cashfree_app_id
      - CASHFREE_SECRET_KEY=your_cashfree_secret_key
      - CASHFREE_ENV=PROD
      - FAST2SMS_API_KEY=your_fast2sms_api_key
    ports:
      - "8000:8000"
    depends_on:
      - mongodb
    volumes:
      - backend_uploads:/app/uploads
    networks:
      - healthradar-network

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    container_name: healthradar-frontend
    restart: unless-stopped
    ports:
      - "80:80"
    depends_on:
      - backend
    networks:
      - healthradar-network

volumes:
  mongodb_data:
  backend_uploads:

networks:
  healthradar-network:
    driver: bridge
\`\`\`

#### Deploy with Docker
\`\`\`bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild and restart
docker-compose up -d --build
\`\`\`

## Cloud Deployment

### AWS EC2 Deployment
1. Launch an EC2 instance (Ubuntu 20.04)
2. Configure security groups (ports 22, 80, 443)
3. Follow the "Traditional VPS/Server Deployment" steps
4. Use AWS RDS for MongoDB or MongoDB Atlas

### Google Cloud Platform (GCP)
1. Create a Compute Engine instance
2. Configure firewall rules
3. Follow the "Traditional VPS/Server Deployment" steps
4. Use Cloud SQL or MongoDB Atlas

### Heroku Deployment
1. Create a Heroku account
2. Install Heroku CLI
3. Deploy backend and frontend as separate apps
4. Use MongoDB Atlas for database

### DigitalOcean App Platform
1. Create DigitalOcean account
2. Use App Platform for easy deployment
3. Connect GitHub repository
4. Configure environment variables
5. Use MongoDB Atlas

## Environment Configuration

### Production Environment Variables

#### Backend (.env)
\`\`\`env
# Database
MONGO_URL=mongodb://username:password@host:port/database
DB_NAME=healthradar

# Security
JWT_SECRET=<generate using: openssl rand -hex 32>
JWT_EXPIRATION_HOURS=72

# CORS
CORS_ORIGINS=https://yourdomain.com,https://www.yourdomain.com

# Application
APP_URL=https://yourdomain.com

# Payment Gateway
CASHFREE_APP_ID=<your_production_app_id>
CASHFREE_SECRET_KEY=<your_production_secret>
CASHFREE_ENV=PROD

# SMS Service
FAST2SMS_API_KEY=<your_production_api_key>

# File Storage
CLOUDINARY_CLOUD_NAME=<your_cloud_name>
CLOUDINARY_API_KEY=<your_api_key>
CLOUDINARY_API_SECRET=<your_api_secret>
\`\`\`

#### Frontend (.env)
\`\`\`env
REACT_APP_API_URL=https://yourdomain.com/api
REACT_APP_ENABLE_VISUAL_EDITS=false
\`\`\`

## Database Setup

### MongoDB Atlas (Recommended for Production)
1. Create account at https://www.mongodb.com/cloud/atlas
2. Create a new cluster
3. Configure network access (add your server IP)
4. Create database user
5. Get connection string
6. Update MONGO_URL in backend .env

### Self-Hosted MongoDB
\`\`\`bash
# Install MongoDB
sudo apt-get install -y mongodb

# Configure MongoDB for remote access
sudo nano /etc/mongodb.conf
# Change bind_ip to 0.0.0.0

# Restart MongoDB
sudo systemctl restart mongodb

# Create database and user
mongo
> use healthradar
> db.createUser({
    user: "healthradar_prod",
    pwd: "strong_password_here",
    roles: [{role: "readWrite", db: "healthradar"}]
  })
\`\`\`

## Security Considerations

### 1. Environment Variables
- Never commit .env files to git
- Use different secrets for production
- Rotate JWT secrets periodically

### 2. HTTPS/SSL
- Always use HTTPS in production
- Use Let's Encrypt for free SSL certificates
- Configure HTTP to HTTPS redirect

### 3. Database Security
- Use strong passwords
- Enable authentication
- Use IP whitelisting
- Regular backups

### 4. API Security
- Implement rate limiting
- Use CORS properly
- Validate all inputs
- Sanitize user data

### 5. File Uploads
- Validate file types
- Limit file sizes
- Scan for malware
- Use secure storage

### 6. Monitoring
- Setup error logging
- Monitor server resources
- Track API usage
- Setup alerts

## Monitoring and Maintenance

### Setup Logging
\`\`\`bash
# PM2 logs
pm2 logs healthradar-backend

# Nginx logs
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log

# MongoDB logs
sudo tail -f /var/log/mongodb/mongod.log
\`\`\`

### Backup Strategy
\`\`\`bash
# Backup MongoDB
mongodump --uri="mongodb://user:pass@host:27017/healthradar" --out=/backup/$(date +%Y%m%d)

# Automated daily backups
crontab -e
0 2 * * * /usr/bin/mongodump --uri="mongodb://..." --out=/backup/$(date +\%Y\%m\%d)
\`\`\`

### Update Application
\`\`\`bash
# Pull latest changes
cd /home/healthradar/HealthRadar
git pull

# Update backend
cd backend
source venv/bin/activate
pip install -r requirements.txt
pm2 restart healthradar-backend

# Update frontend
cd ../frontend
npm install
npm run build
\`\`\`

## Troubleshooting

### Backend Issues
\`\`\`bash
# Check backend status
pm2 status

# View backend logs
pm2 logs healthradar-backend

# Restart backend
pm2 restart healthradar-backend

# Check MongoDB connection
mongo --host localhost --port 27017 -u user -p password
\`\`\`

### Frontend Issues
\`\`\`bash
# Check nginx status
sudo systemctl status nginx

# Test nginx configuration
sudo nginx -t

# Restart nginx
sudo systemctl restart nginx

# Check nginx error logs
sudo tail -f /var/log/nginx/error.log
\`\`\`

### Database Issues
\`\`\`bash
# Check MongoDB status
sudo systemctl status mongodb

# Restart MongoDB
sudo systemctl restart mongodb

# Check MongoDB logs
sudo tail -f /var/log/mongodb/mongod.log
\`\`\`

### Common Issues

#### Port Already in Use
\`\`\`bash
# Find process using port 8000
sudo lsof -i :8000
# Kill the process
sudo kill -9 <PID>
\`\`\`

#### Permission Denied
\`\`\`bash
# Fix file permissions
sudo chown -R healthradar:healthradar /home/healthradar/HealthRadar
chmod -R 755 /home/healthradar/HealthRadar
\`\`\`

#### MongoDB Connection Failed
- Check MongoDB is running
- Verify connection string
- Check firewall rules
- Verify credentials

## Performance Optimization

### Backend Optimization
- Use Gunicorn with multiple workers
- Enable gzip compression
- Implement caching
- Use connection pooling for MongoDB

### Frontend Optimization
- Enable code splitting
- Optimize images
- Use CDN for static assets
- Enable browser caching
- Minify CSS and JavaScript

### Database Optimization
- Create indexes on frequently queried fields
- Use projection to limit returned fields
- Implement pagination
- Regular database maintenance

## Scaling Considerations

### Horizontal Scaling
- Load balancer (Nginx, HAProxy)
- Multiple backend instances
- Session management with Redis
- Distributed file storage

### Vertical Scaling
- Upgrade server resources
- Optimize database queries
- Implement caching layer
- Use CDN for static files

---

## Support

For deployment support, please:
1. Check the troubleshooting section above
2. Review application logs
3. Create an issue on GitHub
4. Contact support@healthradar.com

## Additional Resources

- [FastAPI Documentation](https://fastapi.tiangolo.com/)
- [React Documentation](https://react.dev/)
- [MongoDB Documentation](https://docs.mongodb.com/)
- [Nginx Documentation](https://nginx.org/en/docs/)
- [PM2 Documentation](https://pm2.keymetrics.io/)
- [Let's Encrypt](https://letsencrypt.org/)

---

Last Updated: November 2025
