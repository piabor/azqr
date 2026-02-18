# AzQR

Java library for encoding and decoding QR payloads in EMV-style TLV format.

## What this library provides

- Public API via `com.piabor.azqr.AzQR`
- Reflection-based TLV codec for `ID(2) + LEN(2) + VALUE`
- Nested template support based on generated model classes
- Automatic CRC-16/CCITT handling for tag `63`
- Field validation from YAML spec metadata (`format`, length, required)
- Extra business rule validation (dynamic QR, terminal rules, fee rules)

## Project layout

- `src/main/java/com/piabor/azqr/AzQR.java`: Public facade (`encode`, `decode`)
- `src/main/java/com/piabor/azqr/tlv/*`: Internal TLV parser/encoder and validators
- `src/main/resources/spec/azqr-spec.yaml`: AzQR schema and field metadata
- `src/azqrgen/java/com/piabor/azqr/*`: Code generator for model classes
- `build/generated/sources/azqr/main/java/com/piabor/azqr/model/*`: Generated model classes (build output)
- `docs/`: Documentation
- `examples/`: Runnable examples

## Requirements

- JDK 17+
- Gradle wrapper (`./gradlew`)

## Build

```bash
./gradlew clean build
```

The build runs source generation from `src/main/resources/spec/azqr-spec.yaml` before compilation.

## Maven coordinates

From the Gradle build configuration:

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

## Quick usage

```java
import com.piabor.azqr.AzQR;
import com.piabor.azqr.model.AzQRPayload;

String qr = "3906MPV00240328774c6cfcfb149a79546c4f3fbea372100020101021226300002010314123465789012340402022720000205011012345678902816394653786234652836330010THISISABIC0108MPRQ-ATP02036133720071012345678901102RT520458125303944540556.905502035702055802AZ5911My Merchant6004Baku6106AZ100062460316My Merchant Baku0901B101012345678901103400630402B7";

AzQRPayload payload = AzQR.decode(qr);
String encoded = AzQR.encode(payload);
```

See `docs/Usage.md` and `examples/` for runnable instructions.

## Testing

```bash
./gradlew test
```

## Publishing notes

The Gradle config includes Maven publishing and optional signing/Nexus upload configuration.

## License

Apache License 2.0. See `LICENSE`.
