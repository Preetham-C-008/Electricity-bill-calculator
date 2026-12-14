# Deployment guide (beginner friendly)

Goal: put the code on **GitHub**, then publish a public website on **Render**.
These steps need *your* accounts. Nobody else can do them for you, and you should never share your passwords.

## Part 1: GitHub

### 1. Create an account
1. Go to github.com and click **Sign up**. Use your college or personal email and verify it.

### 2. Create the repository
1. Click **+** (top right) then **New repository**.
2. Name: `electricity-bill-calculator`. Choose **Public**. Do **not** tick "Add a README". Click **Create repository**.

### 3. Upload the project (no software to install)
1. Unzip the project ZIP on your computer.
2. On the empty repository page click **uploading an existing file**.
3. Open the unzipped `electricity-bill-calculator` folder, select **everything inside it** (including the hidden-looking `.github` folder and `.gitignore`), and drag it into the browser.
4. Wait until all files are listed, then click **Commit changes**.
5. If GitHub says too many files, upload in two batches (for example, `src` first, then the rest).

### 4. Check the automatic build
1. Open the **Actions** tab. The **Build and test** job starts by itself.
2. A green tick means Maven compiled the code, the tests passed and the JAR was made.
3. **If it shows a red cross, copy the error text and send it to me.** I have not been able to run Maven myself, so this first real build is where any small mistake will appear, and fixing it is expected.

### Security check before publishing
The project contains no passwords, API keys or tokens. We searched the files to confirm (see `docs/TEST_REPORT.md`). Do not add any.

## Part 2: Render

### 1. Create the account
1. Go to render.com and click **Get Started**. Choose **Sign in with GitHub** and allow access (you can limit it to this one repository).

### 2. Create the web service
1. Click **New +** then **Blueprint** and select your `electricity-bill-calculator` repository. Render reads `render.yaml`.
   (Alternative: **New +** then **Web Service**, pick the repository, set **Language/Runtime = Docker**, plan **Free**.)
2. Confirm the **Free** plan and click **Apply / Create**.
3. Wait for the build (about 5 to 10 minutes the first time). The log ends with the app starting.
4. Render shows your public address at the top of the service page. It ends with `.onrender.com`. **That is your website URL.**

### 3. Test it online
1. Open the URL. The Home page should appear.
2. Click **Calculate Bill**. Enter: Name `Asha Rao`, ID `DOM-1001`, Domestic, previous `1000`, current `1250`.
3. The total payable must be **Rs. 1,487.50**.
4. Try the Print button, an empty name, and current lower than previous (you should see clear error messages).
5. Open the URL on your phone to check the mobile layout.

### Things to know about the free plan
- A free service usually goes to sleep when nobody uses it. The first visit after a break can take up to a minute. Open the URL a few minutes before your evaluation.
- The port is handled automatically: the app reads Render's `PORT` variable (`server.port=${PORT:8080}`).

## Part 3: After deployment
Send me the Render URL and the GitHub URL. I will help you check them against the final verification list. I can only confirm a URL works if I can open it, so if I cannot, I will say so.
