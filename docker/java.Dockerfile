# Compiles and runs the book's Java/JDBC examples against the compose postgres.
# See the `java` service in docker-compose.tools.yml.
FROM eclipse-temurin:25-jdk
ARG PGJDBC_VERSION=42.7.15
ARG PGJDBC_SHA256=9776fca62dfc84f312d5c1aff9791f6f3cf56d518a8eca4a3a8dca7a95ef8881
ADD --checksum=sha256:${PGJDBC_SHA256} \
    https://repo1.maven.org/maven2/org/postgresql/postgresql/${PGJDBC_VERSION}/postgresql-${PGJDBC_VERSION}.jar \
    /opt/pgjdbc/postgresql.jar
ENV CLASSPATH=/opt/pgjdbc/postgresql.jar:.
WORKDIR /usr/src/taop
