# Usage

## Build from source

```bash
./gradlew clean build
```

This runs code generation and compiles both generated and hand-written classes.

## Generated model classes

The library generates model classes from YAML into package:

- `com.piabor.azqr.model`

Main entrypoint:

- `com.piabor.azqr.AzQR`

## Decode and encode

```java
import com.piabor.azqr.AzQR;
import com.piabor.azqr.model.AzQRPayload;

String qr = "3906MPV00240328774c6cfcfb149a79546c4f3fbea372100020101021226300002010314123465789012340402022720000205011012345678902816394653786234652836330010THISISABIC0108MPRQ-ATP02036133720071012345678901102RT520458125303944540556.905502035702055802AZ5911My Merchant6004Baku6106AZ100062460316My Merchant Baku0901B101012345678901103400630402B7";

AzQRPayload payload = AzQR.decode(qr);
String encoded = AzQR.encode(payload);
```

## Run the included example class

```bash
ROOT_DIR="$(git rev-parse --show-toplevel)"
"$ROOT_DIR/gradlew" -q -p "$ROOT_DIR" jar
JAR_PATH="$(find "$ROOT_DIR/build/libs" -maxdepth 1 -type f -name '*.jar' | grep -Ev '(sources|javadoc)\.jar$' | head -n 1)"
javac -cp "$JAR_PATH" -d "$ROOT_DIR/examples/out" "$ROOT_DIR/examples/QuickStart.java"
java -cp "$JAR_PATH:$ROOT_DIR/examples/out" QuickStart
```

## Using as a dependency

Coordinates from this project (`build.gradle`, `settings.gradle`, `gradle.properties`):

- Group: `com.piabor`
- Artifact: `azqr`
- Version: `1.0.0`

Gradle:

```groovy
implementation "com.piabor:azqr:1.0.0"
```

Maven:

```xml
<dependency>
  <groupId>com.piabor</groupId>
  <artifactId>azqr</artifactId>
  <version>1.0.0</version>
</dependency>
```
