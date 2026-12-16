# Build the existing Jakarta Servlet application into a WAR.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
COPY WEB-INF ./WEB-INF
COPY *.html ./
COPY css ./css
COPY js ./js
COPY images ./images

RUN mvn -B clean package

# Run the WAR on Tomcat 10.1 (Jakarta Servlet 6.0).
FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/ROOT
COPY --from=build /app/target/bank-management-system.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
