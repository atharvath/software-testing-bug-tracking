@echo off
cd /d "c:\Users\Pccoe\Desktop\Pccoe_ArtCircle-master"
if not exist .git (
    git init
)
git config user.name "Pccoe"
git config user.email "pccoe@desktop-ntqvrum"
git remote add origin https://github.com/atharvath/software-testing-bug-tracking.git 2>nul
git add .
git commit -m "Add login bug: allow empty email field" --allow-empty
git push -u origin master:main
echo Upload complete.
pause