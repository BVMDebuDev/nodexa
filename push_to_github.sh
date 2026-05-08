#!/bin/bash

# This script helps fix common push errors and completes the push to GitHub.

echo "Setting up git configuration..."
git config http.postBuffer 524288000

echo "Current remote URL:"
git remote -v

echo ""
echo "Attempting to push to 'main' branch..."
echo "If prompted, please enter your GitHub Username and Personal Access Token (PAT)."
echo "Note: GitHub no longer accepts account passwords for git push."

# Try a normal push first
if git push -u origin main; then
    echo "Push successful!"
else
    echo ""
    echo "Push failed. Trying to force push (in case the remote repo is not empty)..."
    echo "WARNING: This will overwrite anything on the remote repository."
    read -p "Do you want to force push? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        git push -f -u origin main
    else
        echo "Push cancelled."
    fi
fi
