# StayTrack – Team Contribution Guide

Welcome to the StayTrack engineering team! Since there are 7 of us collaborating on this Spring Boot backend, it is critical that we follow a strict Git workflow so we don't overwrite each other's code.

Please follow these exact steps when picking up a new feature or task.

---

## 🚀 1. Getting Started (First Time Only)

Instead of downloading a ZIP file, you should strictly use Git to clone the repository so you have access to the version history.

1. **Clone the Repository** to your local machine:
   ```bash
   git clone https://github.com/itharunaakash/StayTrack.git
   ```
2. **Navigate into the folder**:
   ```bash
   cd StayTrack
   ```

---

## 🌿 2. Starting Work on a New Feature

**Never write code directly on the `main` branch.**
Before you write a single line of code, you must create your own "Branch".

### Branch Naming Convention (CRITICAL)
Your branch must follow this exact format: `<your-name>/<feature-name>`

**Examples:**
- `tharun/login`
- `tharun/hostel-crud`
- `alex/room-booking`

### How to Create Your Branch
1. Make sure you are up to date with the latest `main` code:
   ```bash
   git checkout main
   git pull origin main
   ```
2. Create and switch to your new branch:
   ```bash
   git checkout -b your-name/feature-name
   ```
3. Now you can open the code in IntelliJ/Eclipse/VS Code and start coding!

---

## 💾 3. Saving Your Work

As you make progress on your feature, commit your changes frequently to your branch.

1. Add your modified files:
   ```bash
   git add .
   ```
2. Write a clear, descriptive commit message:
   ```bash
   git commit -m "Added the Hostel Entity and Repository"
   ```
3. Push your branch up to GitHub so everyone can see it:
   ```bash
   git push -u origin your-name/feature-name
   ```
   *(Note: You only need the `-u origin ...` part the first time you push. After that, just `git push` is enough).*

---

## 🔀 4. Raising a Merge Request (Pull Request)

Once your feature is 100% complete, tested, and pushed to GitHub, you need to merge it into the `main` branch via a Pull Request (PR).

1. Go to the GitHub repository online: [https://github.com/itharunaakash/StayTrack](https://github.com/itharunaakash/StayTrack)
2. You will see a green button that says **"Compare & pull request"** next to your recently pushed branch. Click it.
3. **Fill out the Pull Request Form:**
   - **Title:** Be descriptive (e.g., "Implemented Hostel CRUD operations").
   - **Description:** Briefly explain what files you changed and what modules you built.
4. Click **"Create pull request"**.
5. **DO NOT MERGE IT YOURSELF.** 
   - Wait for another team member or Tharun to review your code. 
   - If they ask for changes, go back to your code, make the changes, `git add .`, `git commit -m "fixed feedback"`, and `git push`. The PR will update automatically!
6. Once approved, the reviewer will click **"Merge pull request"**, successfully bringing your code into the `main` branch.

---

## 🔄 5. Staying Up to Date

While you are working on your branch for a few days, other teammates will be merging *their* code into `main`. To avoid massive "Merge Conflicts", you should regularly pull their code into your branch.

Every morning, run this from your feature branch:
```bash
git pull origin main
```
This guarantees your feature branch always has the latest updates from the rest of the team!
