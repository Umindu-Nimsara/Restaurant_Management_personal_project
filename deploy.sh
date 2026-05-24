#!/bin/bash

# Restaurant Management System - Render Deployment Script

echo "🚀 Starting deployment preparation..."

# Check if git is initialized
if [ ! -d ".git" ]; then
    echo "📝 Initializing Git repository..."
    git init
fi

# Add all files
echo "📦 Adding files to Git..."
git add .

# Commit changes
echo "💾 Committing changes..."
read -p "Enter commit message: " commit_message
git commit -m "$commit_message"

# Check if remote exists
if ! git remote get-url origin > /dev/null 2>&1; then
    echo "🔗 Adding GitHub remote..."
    read -p "Enter your GitHub repository URL: " repo_url
    git remote add origin $repo_url
fi

# Push to GitHub
echo "⬆️ Pushing to GitHub..."
git push -u origin main

echo "✅ Code pushed to GitHub!"
echo ""
echo "📋 Next steps:"
echo "1. Go to https://render.com"
echo "2. Create a new Web Service for backend"
echo "3. Create a new Static Site for frontend"
echo "4. Follow the RENDER_DEPLOYMENT_GUIDE.md for detailed instructions"
echo ""
echo "🌐 Your app will be available at:"
echo "   Backend: https://your-backend-name.onrender.com"
echo "   Frontend: https://your-frontend-name.onrender.com"