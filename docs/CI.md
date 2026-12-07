# Understanding CI with the Zonexa login test

**Continuous integration (CI)** means automatically checking new code as it comes into a shared project. Remember four words: **Push → Build → Test → Report**. In this project, the question the browser test answers is simple: *Can a user sign in, verify their email and phone, and reach the Dashboard?*

## Follow one change

Suppose you change the XPath for the **Log in** button in `LoginPage.java`.

1. **Build.** Open a pull request targeting `main`. GitHub starts an Ubuntu runner, checks out your code, sets up Java 17, and runs `mvn -DskipTests package`. Maven compiles the page objects and the JUnit test. A misspelled Java method can fail here. A valid Java string containing the wrong XPath can still compile.
2. **Test.** After the change reaches `main`, GitHub builds again. Once that succeeds, JUnit runs `LoginTest` in Chrome. Selenium clicks **Log in**, verifies the email OTP, verifies the mobile OTP, and checks the **Dashboard** heading. If the new XPath cannot find the button, the test can time out at the click.
3. **Report and deliver.** Open the workflow run to see which job and step passed or failed. When JUnit produces an XML report, GitHub saves it as `junit-results`, including after a failed test if the run was not cancelled. After a successful test, GitHub also publishes `zonexa-login-pom`, a downloadable ZIP containing `pom.xml` and `src/`. That ZIP is the delivery step for this framework.

## When will my test run?

| What you do | Build | Live login test |
| --- | --- | --- |
| Push a commit to `main` | Runs | Runs after a successful build |
| Open or update a pull request targeting `main` | Runs | Skipped |
| Choose **Run workflow** and select `main` | Runs | Runs after a successful build |
| Push to `documentation` without an open pull request | No automatic run | No automatic run |

## Read the YAML in four questions

Open the [workflow file](../.github/workflows/login-ci.yml) and read it from top to bottom.

| Question | What to look for |
| --- | --- |
| **When does it start?** | `on` lists the triggers. `workflow_dispatch` enables the **Run workflow** button. |
| **Where does it run?** | `runs-on: ubuntu-24.04` selects the GitHub machine. `setup-java` installs Java 17 for Maven. |
| **What runs first?** | `jobs` contains `build` and `login`. Under `login`, `needs: build` makes the browser test wait for a successful build. The `if` line limits live login to `main` outside pull requests. |
| **What does each step do?** | `uses` calls an action such as checking out code or uploading a report. `run` executes a command. `xvfb-run` gives Chrome a virtual display, and `-Dtest=LoginTest` selects the JUnit class. |

The password and development OTP come from the GitHub Actions secrets `ZONEXA_DEV_ADMIN_PASSWORD` and `ZONEXA_DEV_OTP`. The workflow passes them to the login step as environment variables. Java reads them with `System.getenv(...)`.

## Try it on GitHub

1. Open [Zonexa login CI and delivery](https://github.com/Kartikbg-11/Zonexaadminautomation1.0/actions/workflows/login-ci.yml).
2. Click **Run workflow**, select **main**, and confirm **Run workflow**.
3. Open the new run. First check **Build Maven framework**, then **Verify login and deliver framework**. If a job is red, expand its first failed step. A compiler error points you to a Java file and line. A Selenium timeout points you to the browser action or page assertion that was waiting.
4. On the run summary, scroll to **Artifacts**. Open `junit-results` for the test result or `zonexa-login-pom` for the working project. You can practise reading both jobs in this [successful run](https://github.com/Kartikbg-11/Zonexaadminautomation1.0/actions/runs/47820920632).

**Interview answer:** “I used GitHub Actions to check my Selenium project. On a pull request, Maven compiles the code. On main, JUnit runs the two-step login in Chrome. I know the flow passed when Selenium sees the Dashboard heading, and I can download the test result from the run.”
