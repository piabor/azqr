package com.piabor.azqr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.piabor.azqr.model.AzQRPayload;
import org.junit.jupiter.api.Test;

public class AzQRTest {

  @Test
  void decode_then_encode_roundtrip() {
    String qr = "3906MPV00240328774c6cfcfb149a79546c4f3fbea3721000201010212263000020103141234657890"
        + "12340402022720000205011012345678902816394653786234652836330010THISISABIC0108MPRQ-ATP0203"
        + "6133720071012345678901102RT520458125303944540556.905502035702055802AZ5911My Merchant6004"
        + "Baku6106AZ100062460316My Merchant Baku0901B101012345678901103400630402B7";

    AzQRPayload payload = AzQR.decode(qr);

    // basic sanity checks
    assertNotNull(payload);
    assertNotNull(payload.getEmvQrVersion());
    assertNotNull(payload.getQrType());

    // encode back
    String encoded = AzQR.encode(payload);

    assertNotNull(encoded);
    assertTrue(encoded.contains("6304"), "CRC tag must exist");

    // Compare ignoring CRC value
    String a = stripCrcValue(qr);
    String b = stripCrcValue(encoded);
    assertEquals(a, b, "TLV content must match ignoring CRC value");
  }

  private static String stripCrcValue(String s) {
    int idx = s.indexOf("6304");
    if (idx < 0) {
      return s;
    }
    // Keep "6304" but remove the 4-byte CRC value after it
    return s.substring(0, idx + 4);
  }

}
