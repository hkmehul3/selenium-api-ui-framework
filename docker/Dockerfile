# Runs the test suite itself inside a container — pairs with docker-compose.yml's
# Grid services so CI needs nothing installed but Docker.
#
# Build: docker build -t test-runner -f docker/Dockerfile .
# Run:   docker run --network host \
#          -e env=staging -e STAGING_UI_USERNAME=... -e STAGING_UI_PASSWORD=... \
#          -v "$(pwd)/target:/app/target" test-runner

FROM maven:3.9-eclipse-temurin-17

WORKDIR /app
COPY pom.xml .
# Warm the dependency cache in its own layer so code changes don't re-download the internet
RUN mvn -B dependency:go-offline

COPY . .

ENTRYPOINT ["mvn", "test", "-Dremote.grid.enabled=true", "-Dremote.grid.url=http://selenium-hub:4444/wd/hub"]
