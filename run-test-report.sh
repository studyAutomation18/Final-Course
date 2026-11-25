
#!/bin/bash

# Navigate to project directory
cd "$(dirname "$0")" || exit 1

# Remove old test results
rm -rf target/allure-results

# Run TestNG test
mvn -Dtest=HomePageTest#testInputInvalidSearch test

# Check whether Allure generated results
if [ -d "target/allure-results" ] &&
   [ -n "$(ls -A target/allure-results)" ]; then

    echo "Opening Allure Report..."

    # Automatically open report in browser
    allure serve target/allure-results

else
    echo "No Allure results found."
fi
