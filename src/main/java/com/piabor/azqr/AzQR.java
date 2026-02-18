package com.piabor.azqr;

import com.piabor.azqr.model.AzQRPayload;
import com.piabor.azqr.tlv.TlvCodec;
import com.piabor.azqr.tlv.TlvParseException;
import com.piabor.azqr.tlv.TlvValidationException;

/**
 * Public facade for TLV encode/decode.
 *
 * <p>This class delegates to {@link TlvCodec} which:
 * <ul>
 *   <li>parses EMV-style TLV: {@code ID(2)+LEN(2)+VALUE}</li>
 *   <li>maps tags to fields using {@code @TlvField}</li>
 *   <li>supports nested templates</li>
 *   <li>validates constraints from the generated metadata</li>
 *   <li>verifies/appends CRC (tag 63)</li>
 * </ul>
 *
 * @author <a href="https://github.com/piabor">Emil Suleymanli</a>
 */
public final class AzQR {

  private AzQR() {
  }

  /**
   * Decodes an AzQR TLV string into {@link AzQRPayload}.
   *
   * @param qr full QR string (TLV, optionally including CRC tag 63)
   * @return decoded payload
   * @throws TlvParseException      if the TLV structure is invalid
   * @throws TlvValidationException if validation or CRC fails
   */
  public static AzQRPayload decode(String qr) {
    return TlvCodec.decodeRoot(qr, AzQRPayload.class);
  }

  /**
   * Encodes {@link AzQRPayload} into an AzQR TLV string and appends CRC (tag 63).
   *
   * @param payload payload to encode
   * @return encoded TLV string with CRC tag 63
   * @throws TlvValidationException if required fields are missing
   */
  public static String encode(AzQRPayload payload) {
    return TlvCodec.encodeRoot(payload);
  }

}
