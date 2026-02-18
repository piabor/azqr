# AzQR Library Specification

## Scope

This document describes the implemented behavior of this library, not the full national IPS QR document.

## Encoding model

- TLV format: `ID(2) + LEN(2) + VALUE`
- Root payload type: `com.piabor.azqr.model.AzQRPayload`
- Nested tags are represented by template fields and recursively encoded/decoded
- CRC tag is `63` with fixed length `04`

## Source of truth

- Field schema is defined in `src/main/resources/spec/azqr-spec.yaml`
- Java model classes are generated into `com.piabor.azqr.model`
- Generation task: `generateAzQRSources`

## Root tags (AzQRPayload)

- `39` `azqrSpecVersion` (an, 6, required)
- `40` `azqrUuid` (an, 32, required)
- `00` `emvQrVersion` (n, 2, required)
- `01` `qrType` (n, 2, required)
- `26` `mainData` (template, required)
- `27` `subjectIdentifier` (template, required)
- `36` `ipsSpecificFields` (template, required)
- `52` `merchantCategoryCode` (n, 4, required)
- `53` `transactionCurrency` (n, 3, required)
- `58` `countryCode` (a, 2, required)
- `59` `merchantName` (u, 1..25, required)
- `60` `merchantCity` (u, 1..15, required)
- `63` `crc` (an, 4, CRC)

## Validation behavior

### Structural

- Invalid tag/length framing throws `TlvParseException`
- Missing required fields throw `TlvValidationException`
- Length and format constraints are enforced from `@TlvField` metadata

### Format checks

- `n`: digits only
- `a`: letters only
- `an`: alphanumeric
- `ans`: alphanumeric and limited symbols (`. , - _ ! ~`)
- `u`: unrestricted UTF-8 text

### Special values

- Raw value `***` is accepted as a placeholder bypassing format restrictions
- Numeric values may be left-padded with `0` during encoding if shorter than `minLen`

### CRC

- On encode, CRC is appended automatically as `6304XXXX`
- On decode, if tag `63` is present, CRC is validated

### Business rules (`AzQRValidator`)

- Dynamic QR (`01=12`) requires `26/03` (`qrUniqueId`)
- `37/07` (`terminalNumber`) required when `26/04` (`terminalType`) is not `01` or `07`
- If `55=02`, tag `56` must be present
- If `55=03`, tag `57` must be present
- In template `37`, `10` (`pin`) and `11` (`refundAttribute`) cannot coexist

## API

- `AzQR.decode(String qr) -> AzQRPayload`
- `AzQR.encode(AzQRPayload payload) -> String`

Internal codec classes are in `com.piabor.azqr.tlv` and are not intended as public API.
