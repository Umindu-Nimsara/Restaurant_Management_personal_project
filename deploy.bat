@echo off
REM Restaurant Management System - Render Deployment Script (Windows)

echo 🚀 Starting deployment preparation...

REM Check if git is initialized
if not exist ".git" (
    echo 📝 Initializing Git repository...
    git init
)

REM Add all files
echo 📦 Adding files to Git...
git add .

REM Commit changes
echo 💾 Committing changes...
set /p commit_message="Enter commit message: "
git commit -m "%commit_message%"

REM Check if remote exists
git remote get-url origin >nul 2>&1
if errorlevel 1 (
    echo 🔗 Adding GitHub remote...
    set /p repo_url="Enter your GitHub repository URL: "
    git remote add origin %repo_url%
)

REM Push to GitHub
echo ⬆️ Pushing to GitHub...
git push -u origin main

echo ✅ Code pushed to GitHub!
echo.
echo 📋 Next steps:
echo 1. Go to https://render.com
echo 2. Create a new Web Service for backend
echo 3. Create a new Static Site for frontend
echo 4. Follow the RENDER_DEPLOYMENT_GUIDE.md for detailed instructions
echo.
echo 🌐 Your app will be available at:
echo    Backend: https://your-backend-name.onrender.com
echo    Frontend: https://your-frontend-name.onrender.com

pause