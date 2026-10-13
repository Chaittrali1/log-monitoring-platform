FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY lib/ lib/
COPY src/ src/

RUN mkdir out && javac -d out -sourcepath src/main/java -cp "lib/*" \
    src/main/java/com/logmonitor/LogReader.java \
    src/main/java/com/logmonitor/App.java

CMD ["java", "-cp", "out:lib/*", "com.logmonitor.LogReader"]