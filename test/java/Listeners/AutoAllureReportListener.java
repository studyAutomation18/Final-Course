
package Listeners;

import org.testng.IExecutionListener;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class AutoAllureReportListener implements IExecutionListener {

    @Override
    public void onExecutionFinish() {

        System.out.println("===== TESTNG FINISHED =====");

        try {
            Path projectDir = Path.of(
                    System.getProperty("user.dir")
            );

            // 1. Find Allure Results
            Path resultsDir = projectDir.resolve(
                    "target/allure-results"
            );

            if (!Files.isDirectory(resultsDir)) {
                resultsDir = projectDir.resolve(
                        "allure-results"
                );
            }

            if (!Files.isDirectory(resultsDir)) {
                System.err.println(
                        "Allure results folder not found!"
                );
                return;
            }

            System.out.println(
                    "Results: " + resultsDir
            );

            // 2. Find Allure CLI on Mac
            String allure = "/opt/homebrew/bin/allure";

            if (!Files.isExecutable(Path.of(allure))) {
                allure = "/usr/local/bin/allure";
            }

            if (!Files.isExecutable(Path.of(allure))) {
                allure = "allure";
            }

            // 3. Report output directory
            Path reportDir = projectDir.resolve(
                    "target/allure-report"
            );

            // 4. Generate HTML report
            ProcessBuilder generate =
                    new ProcessBuilder(
                            allure,
                            "generate",
                            resultsDir.toString(),
                            "-o",
                            reportDir.toString(),
                            "--clean"
                    );

            generate.directory(projectDir.toFile());

            generate.redirectErrorStream(true);
            generate.redirectOutput(
                    new File(
                            projectDir.toFile(),
                            "allure-generate.log"
                    )
            );

            Process generateProcess = generate.start();

            int exitCode = generateProcess.waitFor();

            if (exitCode != 0) {
                System.err.println(
                        "Report generation failed. Check allure-generate.log"
                );
                return;
            }

            System.out.println(
                    "Allure report generated successfully!"
            );

            // 5. Automatically open report
            ProcessBuilder open =
                    new ProcessBuilder(
                            allure,
                            "open",
                            reportDir.toString()
                    );

            open.directory(projectDir.toFile());
            open.redirectErrorStream(true);

            open.redirectOutput(
                    new File(
                            projectDir.toFile(),
                            "allure-server.log"
                    )
            );

            Process openProcess = open.start();

            System.out.println(
                    "Allure open process started: "
                            + openProcess.pid()
            );

        } catch (Exception e) {

            System.err.println(
                    "Failed to open Allure Report: "
                            + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
