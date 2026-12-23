# Runs the suite itself in a container against a Grid (the browsers live on the Grid nodes).
#   docker build -f docker/Dockerfile -t toolshop-ui-tests .
#   docker run --rm --network host -e SUITE=smoke -e GRID_URL=http://localhost:4444 toolshop-ui-tests
FROM maven:3.9-eclipse-temurin-21
WORKDIR /tests
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN ./mvnw -q -B dependency:go-offline
COPY . .
ENV SUITE=smoke ENV=qa BROWSER=chrome GRID_URL=http://selenium-hub:4444 RETRY=1
CMD ["sh", "-c", "./mvnw -B verify -Dsuite=$SUITE -Denv=$ENV -Dbrowser=$BROWSER -Dgrid=true -Dgrid.url=$GRID_URL -Dheadless=true -Dretry=$RETRY"]
