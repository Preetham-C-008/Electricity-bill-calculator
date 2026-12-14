# Running on Windows and carrying it on a pen drive

## What you need
- The file **`electricity-bill-calculator.jar`** (how to get it: see *Getting the JAR* below).
- **Java 17 or newer** (a "JRE" is enough). Two ways:
  - **A. Portable Java on the pen drive (best, works on any Windows PC, even offline).**
  - **B. Java installed on the PC.**

## Getting the JAR (without installing Maven on your old laptop)
1. Put the project on GitHub (see `DEPLOYMENT_GUIDE.md`, Part 1).
2. Open your repository, go to the **Actions** tab, open the latest **Build and test** run.
3. At the bottom, under **Artifacts**, download **electricity-bill-calculator-jar** (it comes as a ZIP). Unzip it to get `electricity-bill-calculator.jar`.

(If you already have Maven and Java 17 on a PC, you can run `mvn clean package` instead. The JAR is created in the `target` folder.)

## Option A: Pen drive with portable Java
1. On a computer **with internet**, search for **Eclipse Temurin 17 JRE Windows x64 zip** (from adoptium.net) and download the **.zip** version, not the installer.
2. Unzip it. Rename the unzipped folder to **`jre`** so that this file exists: `jre\bin\java.exe`.
3. Create a folder on the pen drive, for example `ElectricityBillCalculator`, and copy into it:

```
ElectricityBillCalculator\
    electricity-bill-calculator.jar
    run-electricity-bill.bat        (from the "scripts" folder of the project)
    jre\                            (portable Java, folder from step 2)
```

4. On any Windows PC: plug in the pen drive, open the folder, **double-click `run-electricity-bill.bat`**.
5. A black window opens and the server starts. After about 10 seconds your browser opens at `http://localhost:8080`.
6. Keep the black window open while using the app. **Close it to stop the application.**

No internet is needed after step 3. The app has no database and makes no online calls.

## Option B: Java already installed
1. Check Java: open Command Prompt and type `java -version`. It must say 17 or higher.
2. Put `electricity-bill-calculator.jar` and `run-electricity-bill.bat` in the same folder.
3. Double-click the `.bat` file, or run manually: `java -jar electricity-bill-calculator.jar` and open `http://localhost:8080`.

## Troubleshooting
| Problem | Fix |
|---|---|
| "Java 17 or newer was not found" | Use Option A, or install Java 17 |
| "Port 8080 was already in use" | Close the other program, or run `run-electricity-bill.bat --server.port=9090` and open `http://localhost:9090` |
| Browser shows "can't connect" right away | Wait a few more seconds, then press refresh |
| Windows SmartScreen / firewall asks permission | Allow it for private networks. The app only listens on your own computer's browser |
| 4 GB RAM laptop feels slow | Close other programs. The app uses roughly 150-250 MB |

## Honest status
The `.bat` launcher was written without a Windows machine to test it on. Test it once on your laptop before your evaluation, and tell me if anything behaves differently.
