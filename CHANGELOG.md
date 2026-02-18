# Changelog

All notable changes to this project are documented in this file.

The format is based on Keep a Changelog and this project follows Semantic Versioning.

## [1.0.0] - 2026-02-18

### Added

- Public AzQR facade: `AzQR.decode(String)` and `AzQR.encode(AzQRPayload)`
- Reflection-based EMV-style TLV codec with nested template support
- CRC-16/CCITT generation and verification on tag `63`
- YAML-driven model class generation (`generateAzQRSources`)
- Generated model package: `com.piabor.azqr.model`
- Field-level validation (format, length, required)
- Business rule validator for conditional AzQR constraints
- JUnit roundtrip test for decode/encode consistency
- Release documentation: `README.md`, `docs/Specification.md`, `docs/Usage.md`
- Runnable Java example: `examples/QuickStart.java`
