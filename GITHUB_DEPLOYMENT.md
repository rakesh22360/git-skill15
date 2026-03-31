# GitHub Deployment Guide

## Prerequisites

Before pushing your project to GitHub, ensure you have:
- GitHub account (create one at https://github.com/join if needed)
- Git installed on your machine
- SSH key setup or GitHub CLI configured

---

## Step 1: Create a New Repository on GitHub

1. **Go to GitHub**:
   - Visit https://github.com/new

2. **Create Repository**:
   - **Repository name**: `jwt-auth-portal` (or your preferred name)
   - **Description**: "JWT-Based Authentication & Role Authorization Spring Boot Portal"
   - **Visibility**: Choose `Public` or `Private`
   - **Do NOT initialize** with README (we already have one)
   - Click "Create repository"

3. **Copy the Repository URL**:
   - You'll see the URL after creation, it looks like:
     ```
     https://github.com/yourusername/jwt-auth-portal.git
     ```
     or
     ```
     git@github.com:yourusername/jwt-auth-portal.git
     ```

---

## Step 2: Push to GitHub

### Option A: Using HTTPS (Recommended for beginners)

1. **Add Remote Repository**:
   ```bash
   cd d:\SEM\ 4\Full\ Stack\SpringBootPrograms\skill-15
   git remote add origin https://github.com/yourusername/jwt-auth-portal.git
   ```

2. **Verify Remote**:
   ```bash
   git remote -v
   ```
   Should output:
   ```
   origin  https://github.com/yourusername/jwt-auth-portal.git (fetch)
   origin  https://github.com/yourusername/jwt-auth-portal.git (push)
   ```

3. **Push to GitHub**:
   ```bash
   git branch -M main
   git push -u origin main
   ```

4. **Enter Credentials**:
   - GitHub username
   - Personal Access Token (not password)
   - [Create a PAT](https://github.com/settings/tokens) if needed

### Option B: Using SSH (More secure)

1. **Setup SSH Key** (if not already done):
   ```bash
   ssh-keygen -t ed25519 -C "your.email@example.com"
   ```
   - Press Enter to accept default location
   - Enter passphrase (optional)

2. **Add SSH Key to GitHub Agent**:
   ```bash
   ssh-add ~/.ssh/id_ed25519
   ```

3. **Copy SSH Key to GitHub**:
   - Windows:
     ```bash
     type %USERPROFILE%\.ssh\id_ed25519.pub | clip
     ```
   - Or MacOS/Linux:
     ```bash
     cat ~/.ssh/id_ed25519.pub | pbcopy
     ```

4. **Add to GitHub Settings**:
   - Go to https://github.com/settings/keys
   - Click "New SSH key"
   - Paste your key
   - Click "Add SSH key"

5. **Push Repository**:
   ```bash
   cd d:\SEM\ 4\Full\ Stack\SpringBootPrograms\skill-15
   git remote add origin git@github.com:yourusername/jwt-auth-portal.git
   git branch -M main
   git push -u origin main
   ```

---

## Step 3: Verify Upload

1. **Check GitHub Repository**:
   - Visit: https://github.com/yourusername/jwt-auth-portal
   - You should see all your files

2. **Verify All Files Are There**:
   - [ ] pom.xml
   - [ ] README.md
   - [ ] TESTING.md
   - [ ] JWT_Auth_Portal.postman_collection.json
   - [ ] .gitignore
   - [ ] src/ directory with all Java files
   - [ ] target/ directory is NOT uploaded (ignored by .gitignore)

---

## Step 4: Configure Repository Settings (Optional)

1. **Add Topics**:
   - Go to repository settings
   - Under "About", add topics: `spring-boot`, `jwt`, `security`, `rbac`

2. **Enable Discussions** (Optional):
   - Allow collaboration with discussions

3. **Setup Branches Protection** (Optional):
   - Require pull request reviews before merge

---

## Continuous Updates

### When you make changes:

```bash
# Make your changes to files

# Stage changes
git add .

# Commit changes
git commit -m "Descriptive message about changes"

# Push to GitHub
git push origin main
```

### Example commits:
```bash
# Add new feature
git add features/
git commit -m "feat: Add refresh token functionality"
git push origin main

# Fix bug
git add src/
git commit -m "fix: Correct JWT validation logic"
git push origin main

# Update documentation
git add README.md
git commit -m "docs: Update API documentation"
git push origin main
```

---

## Troubleshooting

### Error: "fatal: remote origin already exists"
**Solution**: 
```bash
git remote remove origin
# Then add origin again with correct URL
```

### Error: "Authentication failed"
**Solution**:
- For HTTPS: Use personal access token, not password
- For SSH: Ensure public key is added to GitHub
- Try: `git remote set-url origin https://github.com/yourusername/repo.git`

### Error: "Updates were rejected because the remote contains work"
**Solution**:
```bash
git pull origin main --allow-unrelated-histories
git push origin main
```

### Large files not pushing?
**Solution**: 
- Our .gitignore already excludes target/ and build directories
- JAR files are excluded from git

---

## Creating Releases (Optional)

After pushing to GitHub, you can create releases:

1. **Create a Release**:
   ```bash
   git tag -a v1.0.0 -m "Initial release: JWT Auth Portal v1.0.0"
   git push origin v1.0.0
   ```

2. **On GitHub**:
   - Go to Releases tab
   - Select your tag
   - Add release notes
   - Attach the JAR file
   - Publish release

---

## GitHub Actions for CI/CD (Optional)

Create file: `.github/workflows/build.yml`

```yaml
name: Build and Test

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      - name: Build with Maven
        run: mvn clean install
```

---

## Sharing Your Repository

Once on GitHub, you can:

1. **Share URL**: `https://github.com/yourusername/jwt-auth-portal`
2. **Invite Collaborators**: Settings > Collaborators
3. **Create Issues**: For bugs or feature requests
4. **Enable Discussions**: For Q&A
5. **Submit to Portfolio**: Add link to your resume/portfolio

---

## Security Best Practices

1. **Never commit secrets**:
   - Remove jwt.secret from application.properties before pushing
   - Use environment variables in production

2. **Review before pushing**:
   ```bash
   git diff
   git status
   ```

3. **Use .gitignore** (already done):
   - Excludes target/, .idea/, .env files
   - Excludes IDE files

---

## Next Steps

After pushing to GitHub:

1. ✅ Verify all files are uploaded
2. ✅ Add a descriptive repository description
3. ✅ Add topics/tags for discovery
4. ✅ Share repository link
5. ✅ Consider adding a GitHub Pages site for documentation
6. ✅ Setup GitHub Actions for CI/CD

---

## Additional Commands Reference

```bash
# View commit history
git log --oneline

# View repository status
git status

# View current branches
git branch -a

# Create a feature branch
git checkout -b feature/new-feature
git push -u origin feature/new-feature

# Merge pull request (if collaborating)
git checkout main
git pull origin main
git merge feature/new-feature
git push origin main

# Undo last commit
git reset --soft HEAD~1

# View remote information
git remote -v
```

---

## Learning Resources

- [GitHub Docs](https://docs.github.com)
- [Git Cheat Sheet](https://github.github.com/training-kit/github-git-cheat-sheet.pdf)
- [GitHub Guides](https://guides.github.com)

---

**Important**: Replace `yourusername` with your actual GitHub username in all commands!

---

**Last Updated**: 2026-03-19
