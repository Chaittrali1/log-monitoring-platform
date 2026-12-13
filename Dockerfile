FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY lib/ lib/
COPY src/ src/

RUN mkdir out && javac -d out -cp "lib/*" $(find src/main -name "*.java")

CMD ["java", "-cp", "out:lib/*", "com.logmonitor.LogReader"]