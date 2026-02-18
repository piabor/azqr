package com.piabor.azqr.tlv;

import com.piabor.azqr.model.AzQRPayload;

/**
 * Validates decoded AzQR payloads according to specification rules.
 *
 * <p>This validator is invoked during TLV decoding and encoding to ensure
 * required fields, constraints, and semantic correctness.
 *
 * @author <a href="https://github.com/piabor">Emil Suleymanli</a>
 */
public final class AzQRValidator {

  private AzQRValidator() {
  }

  /**
   * Validates the given AzQR payload.
   *
   * @param p decoded payload
   * @throws TlvValidationException if validation fails
   */
  @SuppressWarnings("MethodLength")
  public static void validate(AzQRPayload p) {
    if (p == null) {
      throw new TlvValidationException("Payload is null");
    }

    // --- ID 26 / ID 03 conditional: dynamic QR => mandatory
    // Spec: QR type 11=static, 12=dynamic
    // Template 26, field 03: mandatory for dynamic, optional for static
    if (p.getQrType() != null && p.getQrType() == 12) {
      if (p.getMainData() == null || isBlank(p.getMainData().getQrUniqueId())) {
        throw new TlvValidationException(
            "mainData.qrUniqueId (26/03) is required for dynamic QR (01=12)");
      }
    }

    // --- ID 37 / ID 07 conditional: depends on terminalType (26/04)
    // Spec: terminal number required for terminalType not 01 and not 07
    if (p.getMainData() != null && p.getAdditionalData() != null) {
      Integer terminalType = p.getMainData().getTerminalType();
      if (terminalType != null && terminalType != 1 && terminalType != 7) {
        if (isBlank(p.getAdditionalData().getTerminalNumber())) {
          throw new TlvValidationException(
              "additionalData.terminalNumber (37/07) is required for terminalType != 01 and != 07");
        }
      }
    }

    // --- ID 55/56/57 conditional
    if (p.getTipOrConvenienceIndicator() != null) {
      int t = p.getTipOrConvenienceIndicator();
      if (t == 2 && p.getConvenienceFeeFixed() == null) {
        throw new TlvValidationException(
            "convenienceFeeFixed (56) is required when tipOrConvenienceIndicator (55) = 02");
      }
      if (t == 3 && p.getConvenienceFeePercentage() == null) {
        throw new TlvValidationException(
            "convenienceFeePercentage (57) is required when tipOrConvenienceIndicator (55) = 03");
      }
    }

    // --- ID 37: FIN (10) and RefundAttribute (11) cannot be together
    if (p.getAdditionalData() != null) {
      boolean finPresent = !isBlank(p.getAdditionalData().getPin());
      boolean refundPresent = !isBlank(p.getAdditionalData().getRefundAttribute());
      if (finPresent && refundPresent) {
        throw new TlvValidationException(
            "additionalData.pin (37/10) and additionalData.refundAttribute (37/11) "
                + "cannot both be present");
      }
    }
  }

  private static boolean isBlank(String s) {
    return s == null || s.trim().isEmpty();
  }

}
